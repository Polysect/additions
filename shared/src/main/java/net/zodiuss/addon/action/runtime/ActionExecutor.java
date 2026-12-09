package net.zodiuss.addon.action.runtime;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import net.zodiuss.Additions;
import net.zodiuss.core.action.ActionVectors;
import net.zodiuss.platform.ActionPlatform;
import net.zodiuss.addon.action.structure.AddonStructurePlacer;
import net.zodiuss.additions.internal.dropengine.DropEngine;
import org.slf4j.Logger;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ActionExecutor extends DropEngine<ActionContext> {
    public static final ActionExecutor INSTANCE = new ActionExecutor();

    private ActionExecutor() {
        super(List.of(Operation.COMMAND, Operation.ITEM, Operation.BLOCK, Operation.ENTITY,
                Operation.REPEAT, Operation.RANDOM, Operation.FILL, Operation.EXPLOSION, Operation.SOUND,
                Operation.PARTICLE, Operation.STRUCTURE, Operation.EFFECT, Operation.IMPULSE,
                Operation.MESSAGE, Operation.TIME, Operation.DIFFICULTY));
    }

    @Override
    protected ActionContext commandContext(ActionContext context, ActionContext child) {
        return context;
    }

    public void execute(JsonElement root, ActionContext context) {
        try {
            executeElement(root, context);
        } catch (RuntimeException exception) {
            logFailure("execute action", context, exception);
        }
    }

    @Override
    protected void sendMessage(JsonObject action, ActionContext context) {
        context.level().getServer().getPlayerList().broadcastSystemMessage(
                ActionMessages.parse(evaluateString(action.get("message"), context), context.level().registryAccess()), false);
    }

    @Override
    protected void setTime(JsonObject action, ActionContext context) {
        runAtBlock("time set " + evaluateString(action.get("time"), context), context);
    }

    @Override
    protected void setDifficulty(JsonObject action, ActionContext context) {
        runAtBlock("difficulty " + evaluateString(action.get("difficulty"), context), context);
    }

    @Override
    protected void explosion(JsonObject explosion, ActionContext context) {
        ServerLevel level = context.level();
        Optional<Vec3> position = resolveActionPosition(explosion, context);
        if (position.isEmpty()) {
            return;
        }
        int fuse = Math.max(0, getInt(explosion, "fuse", 0, context));
        float power = parseExplosionPower(explosion, context);

        if (explosionsEnabled(level)) {
            triggerExplosion(context, position.get(), fuse, power);
        }
    }

    private boolean explosionsEnabled(ServerLevel level) {
        return level.getGameRules().get(GameRules.TNT_EXPLODES);
    }

    private double evaluateTargetRadiusExpression(String expression, ActionContext context) {
        if (expression.isEmpty()) {
            return 0.0;
        }

        return evaluateNumberOrFallback(new JsonPrimitive(expression), 0.0, context.child(".target"));
    }

    @Override
    protected void logFailure(String action, ActionContext context, RuntimeException exception) {
        Additions.LOGGER.warn(
                "Action {} failed to {} at {} in {} blockPos={} jsonPath={}: {}",
                context.actionId(),
                action,
                context.defaultPos(),
                context.level().dimension().identifier(),
                context.defaultPos(),
                context.path(),
                exception.getMessage(),
                exception
        );
    }

    @Override
    protected Optional<BlockPos> actionOrigin(JsonObject action, ActionContext context) {
        return ActionAnchor.resolveOptional(action, context);
    }

    @Override
    protected CommandSourceStack commandSource(ActionContext context) {
        return ActionPlatform.commandSource(context);
    }

    @Override
    protected int[] parsePlayerOffset(String offset, @Nullable Player player) {
        String body = offset.substring("#pOffset(".length(), offset.length() - 1);
        List<String> parts = splitTopLevel(body, ',');
        int localX = parts.isEmpty() ? 0 : (int) Math.round(Double.parseDouble(parts.get(0).trim()));
        int localZ = parts.size() > 1 ? (int) Math.round(Double.parseDouble(parts.get(1).trim())) : 0;
        return rotatePlayerOffset(localX, localZ, playerDirection(player));
    }

    private static int playerDirection(@Nullable Player player) {
        if (player == null) {
            return 0;
        }

        int rotation = (int) Math.round((player.getYRot() + 180.0) / 90.0) % 4;
        return rotation < 0 ? rotation + 4 : rotation;
    }

    @Override
    protected String leverFacing(@Nullable Player player) {
        String[] facings = {"south", "west", "north", "east"};
        return facings[playerDirection(player)];
    }

    private static int[] rotatePlayerOffset(int x, int z, int rotation) {
        return ActionVectors.rotateHorizontal(x, z, rotation);
    }

    @Override
    protected String textComponent(String rawText, ActionContext context) {
        Map<String, String> props = parseLegacyProps(stripParens(rawText));
        String text = unquote(props.getOrDefault("text", rawText));
        if (ActionMessages.usesFormattedText(text)) {
            return ActionMessages.toJsonString(text, context.level().registryAccess());
        }

        StringBuilder json = new StringBuilder("{\"text\":\"").append(text.replace("\"", "\\\"")).append("\"");

        if (props.containsKey("color")) {
            json.append(",\"color\":\"").append(unquote(props.get("color"))).append("\"");
        }
        if (props.containsKey("bold")) {
            json.append(",\"bold\":").append(props.get("bold"));
        }
        if (props.containsKey("italic")) {
            json.append(",\"italic\":").append(props.get("italic"));
        }

        return json.append('}').toString();
    }

    @Override
    protected String evaluateVector(String resolved, String originalBody, ActionContext context) {
        try {
            return formatMotionVector(new VectorArithmeticParser(resolved, context).parse());
        } catch (VectorParseException exception) {
            throw new IllegalArgumentException("Invalid vector #calc(): " + originalBody, exception);
        }
    }

    @Override
    protected String replaceLookVector(String value, ActionContext context) {
        String marker = "#pLookVector";
        int start = value.indexOf(marker);
        while (start >= 0) {
            int end = start + marker.length();
            double scale = 1.0;

            if (end < value.length() && value.charAt(end) == '*') {
                ParsedScalar scalar = parseLookVectorScalar(value, end + 1, context);
                scale = scalar.value();
                end = scalar.endIndex();
            }

            double[] vec = scaleLookVector(playerLookVector(context.player()), scale);
            String replacement = formatMotionVector(vec);
            value = value.substring(0, start) + replacement + value.substring(end);
            start = value.indexOf(marker, start + replacement.length());
        }

        return value;
    }

    private ParsedScalar parseLookVectorScalar(String value, int start, ActionContext context) {
        while (start < value.length() && Character.isWhitespace(value.charAt(start))) {
            start++;
        }

        if (start >= value.length()) {
            return new ParsedScalar(1.0, start);
        }

        if (value.startsWith("#calc(", start)) {
            int open = start + "#calc(".length() - 1;
            int close = findMatchingParen(value, open);
            if (close < 0) {
                throw new IllegalArgumentException("Unclosed #calc() in look vector scalar");
            }

            String body = value.substring(open + 1, close);
            double result = evaluateArithmeticExpression(applyTemplatesForCalc(body, context));
            return new ParsedScalar(result, close + 1);
        }

        int end = start;
        if (value.charAt(end) == '-' || value.charAt(end) == '+') {
            end++;
        }

        boolean sawDigit = false;
        while (end < value.length()) {
            char character = value.charAt(end);
            if ((character >= '0' && character <= '9') || character == '.') {
                sawDigit = true;
                end++;
                continue;
            }
            break;
        }

        if (!sawDigit) {
            throw new IllegalArgumentException("Expected scalar after #pLookVector*, got '" + value.substring(start) + "'");
        }

        return new ParsedScalar(Double.parseDouble(value.substring(start, end)), end);
    }

    private static double[] playerLookVector(@Nullable Player player) {
        if (player == null) {
            return new double[] {0.0, 0.0, 1.0};
        }

        Vec3 view = player.getViewVector(1.0f);
        double length = view.length();
        if (length < 1.0e-9) {
            return new double[] {0.0, 0.0, 1.0};
        }

        return new double[] {view.x / length, view.y / length, view.z / length};
    }

    private static double[] scaleLookVector(double[] vector, double scale) {
        return new double[] {vector[0] * scale, vector[1] * scale, vector[2] * scale};
    }

    private static String formatMotionVector(double[] vector) {
        return "[" + formatNumber(vector[0]) + "d," + formatNumber(vector[1]) + "d," + formatNumber(vector[2]) + "d]";
    }

    private record ParsedScalar(double value, int endIndex) {
    }

    @Override
    protected String convertTextComponentJson(String jsonObject, ActionContext context) {
        Matcher matcher = Pattern.compile("\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
                .matcher(jsonObject);
        if (!matcher.find()) {
            return jsonObject;
        }

        String text = unescapeJsonString(matcher.group(1));
        if (!ActionMessages.usesFormattedText(text)) {
            return jsonObject;
        }

        return ActionMessages.toJsonString(text, context.level().registryAccess());
    }

    private double parseCalcScalar(String expression, ActionContext context) {
        String resolved = applyTemplatesForCalc(expression, context);
        resolved = replaceCalc(resolved, context);
        if (resolved.isEmpty()) {
            return 0.0;
        }

        return evaluateArithmeticExpression(resolved);
    }

    private static final class VectorParseException extends IllegalArgumentException {
        private VectorParseException(String message) {
            super(message);
        }
    }

    private final class VectorArithmeticParser {
        private final String input;
        private final ActionContext context;
        private int index;

        private VectorArithmeticParser(String input, ActionContext context) {
            this.input = input;
            this.context = context;
            this.index = 0;
        }

        private double[] parse() {
            double[] value = parseExpression();
            skipWhitespace();
            if (index < input.length()) {
                throw new VectorParseException("Unexpected trailing input at index " + index);
            }

            return value;
        }

        private double[] parseExpression() {
            double[] value = parseTerm();
            while (index < input.length()) {
                skipWhitespace();
                if (index >= input.length()) {
                    break;
                }

                char operator = input.charAt(index);
                if (operator == '+') {
                    index++;
                    value = add(value, parseTerm());
                } else if (operator == '-') {
                    index++;
                    value = subtract(value, parseTerm());
                } else {
                    break;
                }
            }

            return value;
        }

        private double[] parseTerm() {
            double[] value = parseUnary();
            while (true) {
                skipWhitespace();
                if (index >= input.length() || input.charAt(index) != '*') {
                    break;
                }

                index++;
                double scale = parseScalarToken();
                value = scaleLookVector(value, scale);
            }

            return value;
        }

        private double[] parseUnary() {
            skipWhitespace();
            if (index < input.length() && input.charAt(index) == '-') {
                index++;
                return negate(parseUnary());
            }

            if (index < input.length() && input.charAt(index) == '+') {
                index++;
                return parseUnary();
            }

            return parsePrimary();
        }

        private double[] parsePrimary() {
            skipWhitespace();
            if (index < input.length() && input.charAt(index) == '[') {
                return parseVectorLiteral();
            }

            if (input.startsWith("#pLookVector", index)) {
                return parseLookVector();
            }

            throw new VectorParseException("Expected vector literal or #pLookVector at index " + index);
        }

        private double[] parseVectorLiteral() {
            expect('[');
            double x = parseScalarComponent();
            expect(',');
            double y = parseScalarComponent();
            expect(',');
            double z = parseScalarComponent();
            expect(']');
            return new double[] {x, y, z};
        }

        private double[] parseLookVector() {
            index += "#pLookVector".length();
            double scale = 1.0;
            skipWhitespace();
            if (index < input.length() && input.charAt(index) == '*') {
                index++;
                scale = parseScalarToken();
            }

            return scaleLookVector(playerLookVector(context.player()), scale);
        }

        private double parseScalarComponent() {
            skipWhitespace();
            int start = index;
            int depth = 0;
            while (index < input.length()) {
                char character = input.charAt(index);
                if (character == '[') {
                    depth++;
                } else if (character == ']' && depth == 0) {
                    // The closing bracket belongs to the surrounding vector
                    // literal, not to its final scalar component.
                    break;
                } else if (character == ']') {
                    depth--;
                } else if (character == ',' && depth == 0) {
                    break;
                }

                index++;
            }

            return parseCalcScalar(input.substring(start, index).trim(), context);
        }

        private double parseScalarToken() {
            skipWhitespace();
            int start = index;
            int bracketDepth = 0;
            while (index < input.length()) {
                char character = input.charAt(index);
                if (character == '[') {
                    bracketDepth++;
                } else if (character == ']') {
                    bracketDepth--;
                } else if (bracketDepth == 0 && (character == '+' || character == '-')) {
                    break;
                }

                index++;
            }

            return parseCalcScalar(input.substring(start, index).trim(), context);
        }

        private void expect(char expected) {
            skipWhitespace();
            if (index >= input.length() || input.charAt(index) != expected) {
                throw new VectorParseException("Expected '" + expected + "' at index " + index);
            }

            index++;
        }

        private void skipWhitespace() {
            while (index < input.length() && Character.isWhitespace(input.charAt(index))) {
                index++;
            }
        }

        private static double[] add(double[] left, double[] right) {
            return new double[] {left[0] + right[0], left[1] + right[1], left[2] + right[2]};
        }

        private static double[] subtract(double[] left, double[] right) {
            return new double[] {left[0] - right[0], left[1] - right[1], left[2] - right[2]};
        }

        private static double[] negate(double[] vector) {
            return new double[] {-vector[0], -vector[1], -vector[2]};
        }
    }

    @Override
    protected void schedule(ServerLevel level, long time, Runnable action) {
        ActionScheduler.schedule(level, time, action);
    }

    @Override
    protected String dimensionId(ServerLevel level) {
        return level.dimension().identifier().toString();
    }

    @Override
    protected Logger logger() { return Additions.LOGGER; }

    @Override
    protected String sourceLabel() { return "Action"; }

    @Override
    protected List<Entity> resolveTargets(JsonObject operation, ActionContext context) {
        return ActionTargets.resolveEntities(operation, context, expression -> evaluateTargetRadiusExpression(expression, context));
    }

    @Override
    protected void syncVelocity(Entity target) { ActionPlatform.syncVelocity(target); }

    @Override
    protected boolean validEffectId(JsonObject effect, String rawId) {
        return effect.has("id") || effect.has("type");
    }

    @Override
    protected void placeStructure(JsonObject placement, ActionContext context, BlockPos worldCenter) {
        AddonStructurePlacer.place(placement, context, worldCenter);
    }

    String expandTemplates(String value, ActionContext context) {
        return replaceLegacyTemplates(value, context);
    }
}
