package dev.jumpity.donutvanishalert;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VanishAlertScreen extends Screen {
    private EditBox titleField;
    private EditBox subtitleField;
    private EditBox chatField;
    private EditBox titleColorField;
    private EditBox subtitleColorField;
    private EditBox accentColorField;
    private EditBox purpleSkyColorField;
    private EditBox purpleFogColorField;

    public VanishAlertScreen() {
        super(Component.literal("Donut Vanish Alert Settings"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 205;
        int right = this.width / 2 + 5;
        int y = 35;

        addRenderableWidget(toggle("Mod", () -> VanishAlertConfig.enabled,
                value -> VanishAlertConfig.enabled = value, left, y, 195));
        addRenderableWidget(toggle("Invisible-player alerts", () -> VanishAlertConfig.alertOnInvisibleFlag,
                value -> VanishAlertConfig.alertOnInvisibleFlag = value, right, y, 200));

        y += 23;
        addRenderableWidget(toggle("Chat announcements", () -> VanishAlertConfig.announceInChat,
                value -> VanishAlertConfig.announceInChat = value, left, y, 195));
        addRenderableWidget(toggle("Nearby-player list", () -> VanishAlertConfig.showNearbyList,
                value -> VanishAlertConfig.showNearbyList = value, right, y, 200));

        y += 23;
        addRenderableWidget(Button.builder(Component.literal("Radius: " + (int) VanishAlertConfig.radius + " blocks"), b -> {
            VanishAlertConfig.radius = VanishAlertConfig.radius >= 128 ? 16 : VanishAlertConfig.radius + 16;
            b.setMessage(Component.literal("Radius: " + (int) VanishAlertConfig.radius + " blocks"));
        }).bounds(left, y, 130, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Alert: " + VanishAlertConfig.alertDurationSeconds + "s"), b -> {
            VanishAlertConfig.alertDurationSeconds = VanishAlertConfig.alertDurationSeconds >= 10 ? 3 : VanishAlertConfig.alertDurationSeconds + 1;
            b.setMessage(Component.literal("Alert: " + VanishAlertConfig.alertDurationSeconds + "s"));
        }).bounds(left + 137, y, 130, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Tint: " + VanishAlertConfig.purpleVisualStrength + "%"), b -> {
            VanishAlertConfig.purpleVisualStrength = VanishAlertConfig.purpleVisualStrength >= 100
                    ? 20 : VanishAlertConfig.purpleVisualStrength + 20;
            b.setMessage(Component.literal("Tint: " + VanishAlertConfig.purpleVisualStrength + "%"));
        }).bounds(left + 274, y, 131, 20).build());

        y += 23;
        addRenderableWidget(toggle("Purple sky", () -> VanishAlertConfig.purpleSkyEnabled,
                value -> VanishAlertConfig.purpleSkyEnabled = value, left, y, 195));
        addRenderableWidget(toggle("Purple fog", () -> VanishAlertConfig.purpleFogEnabled,
                value -> VanishAlertConfig.purpleFogEnabled = value, right, y, 200));

        y += 27;
        titleField = field("Title template  ({player}, {reason})", VanishAlertConfig.titleTemplate, left, y); y += 28;
        subtitleField = field("Subtitle template  ({player}, {reason})", VanishAlertConfig.subtitleTemplate, left, y); y += 28;
        chatField = field("Chat template  ({player}, {reason})", VanishAlertConfig.chatTemplate, left, y); y += 28;
        titleColorField = field("Title colour (#RRGGBB)", VanishAlertConfig.titleColor, left, y); y += 28;
        subtitleColorField = field("Subtitle colour (#RRGGBB)", VanishAlertConfig.subtitleColor, left, y); y += 28;
        accentColorField = field("Accent colour (#RRGGBB)", VanishAlertConfig.accentColor, left, y); y += 28;
        purpleSkyColorField = field("Purple sky colour (#RRGGBB)", VanishAlertConfig.purpleSkyColor, left, y); y += 28;
        purpleFogColorField = field("Purple fog colour (#RRGGBB)", VanishAlertConfig.purpleFogColor, left, y);

        addRenderableWidget(Button.builder(Component.literal("Save settings"), b -> saveAndClose())
                .bounds(this.width / 2 - 100, this.height - 27, 200, 20).build());
    }

    private Button toggle(String name, java.util.function.BooleanSupplier getter,
                          java.util.function.Consumer<Boolean> setter, int x, int y, int width) {
        return Button.builder(toggleText(name, getter.getAsBoolean()), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleText(name, next));
        }).bounds(x, y, width, 20).build();
    }

    private EditBox field(String label, String value, int x, int y) {
        EditBox box = new EditBox(this.font, x, y + 10, 405, 18, Component.literal(label));
        box.setMaxLength(180);
        box.setValue(value);
        addRenderableWidget(box);
        return box;
    }

    private static Component toggleText(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private void saveAndClose() {
        VanishAlertConfig.titleTemplate = titleField.getValue();
        VanishAlertConfig.subtitleTemplate = subtitleField.getValue();
        VanishAlertConfig.chatTemplate = chatField.getValue();
        VanishAlertConfig.titleColor = VanishAlertConfig.normalizeColor(titleColorField.getValue(), "#FF5555");
        VanishAlertConfig.subtitleColor = VanishAlertConfig.normalizeColor(subtitleColorField.getValue(), "#FFFFFF");
        VanishAlertConfig.accentColor = VanishAlertConfig.normalizeColor(accentColorField.getValue(), "#FF5555");
        VanishAlertConfig.purpleSkyColor = VanishAlertConfig.normalizeColor(purpleSkyColorField.getValue(), "#9254D1");
        VanishAlertConfig.purpleFogColor = VanishAlertConfig.normalizeColor(purpleFogColorField.getValue(), "#694187");
        VanishAlertConfig.save();
        onClose();
    }

    @Override
    public void onClose() {
        VanishAlertConfig.save();
        this.minecraft.gui.setScreen(null);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);
        int x = this.width / 2 - 205;
        int y = 35 + 23 * 3 + 27;
        String[] labels = {
                "Title template  ({player}, {reason})",
                "Subtitle template  ({player}, {reason})",
                "Chat template  ({player}, {reason})",
                "Title colour",
                "Subtitle colour",
                "Accent colour",
                "Purple sky colour",
                "Purple fog colour"
        };
        for (String label : labels) {
            graphics.text(this.font, label, x, y, 0xFFFFFFFF, true);
            y += 28;
        }
    }
}
