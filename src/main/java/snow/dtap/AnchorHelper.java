package snow.dtap;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

/**
 * Anchor Helper:
 * Anchor setzen -> Mod wechselt auf Glowstone -> du laedst das Anchor (Rechtsklick)
 * -> Mod wechselt zurueck auf den Anchor-Slot -> du zuendest (Rechtsklick) und kannst direkt das naechste Anchor setzen.
 * Die Mod klickt nie selbst, sie wechselt nur den Slot.
 * An/Aus mit Taste K (aenderbar unter Optionen -> Steuerung -> Verschiedenes).
 */
public final class AnchorHelper {
    /** Pause in Ticks zwischen Anchor setzen und Wechsel auf Glowstone (gegen Ghost Blocks). */
    public static final int SWITCH_DELAY = 2;
    /** Pause in Ticks zwischen "Anchor ist geladen" und Wechsel zurueck. */
    public static final int BACK_DELAY = 1;
    /** So lange (Ticks) wartet die Mod nach dem Wechsel auf Glowstone darauf, dass du laedst. */
    public static final int CHARGE_TIMEOUT = 40;

    static boolean enabled = true;
    static KeyBinding toggleKey;

    enum State { IDLE, TO_GLOWSTONE, CHARGING, TO_BACK }
    static State state = State.IDLE;

    static BlockPos anchorPos;
    static int anchorSlot = -1, glowSlot = -1;
    static int wait = 0;

    private AnchorHelper() {}

    /** Wird vom Mixin aufgerufen, sobald ein Respawn Anchor platziert wurde. */
    public static void onAnchorPlaced(BlockPos pos) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || mc.player == null) return;
        int slot = findSlot(mc, Items.GLOWSTONE);
        if (slot < 0) return;
        anchorSlot = mc.player.getInventory().getSelectedSlot();
        glowSlot = slot;
        anchorPos = pos;
        wait = SWITCH_DELAY;
        state = State.TO_GLOWSTONE;
    }

    static void tick(MinecraftClient mc) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            state = State.IDLE;
            if (mc.player != null)
                mc.player.sendMessage(Text.literal("Anchor Helper: ")
                        .append(enabled ? Text.literal("AN").formatted(Formatting.GREEN)
                                        : Text.literal("AUS").formatted(Formatting.RED)), true);
        }
        if (mc.player == null || mc.world == null || anchorPos == null || state == State.IDLE) return;

        // Anchor weg (weggebuggt oder schon gezuendet) -> abbrechen, ggf. zurueck auf Anchor
        if (!isAnchor(mc)) {
            if (state == State.CHARGING || state == State.TO_BACK) switchBack(mc);
            state = State.IDLE;
            return;
        }

        switch (state) {
            case TO_GLOWSTONE -> {
                if (wait > 0) { wait--; return; }
                if (mc.player.getInventory().getStack(glowSlot).isOf(Items.GLOWSTONE)) {
                    mc.player.getInventory().setSelectedSlot(glowSlot);
                    wait = CHARGE_TIMEOUT;
                    state = State.CHARGING;
                } else state = State.IDLE;
            }
            case CHARGING -> {
                if (charges(mc) > 0) { wait = BACK_DELAY; state = State.TO_BACK; return; }
                if (--wait <= 0) state = State.IDLE; // nicht geladen -> Mod laesst dich in Ruhe
            }
            case TO_BACK -> {
                if (wait > 0) { wait--; return; }
                switchBack(mc);
                state = State.IDLE;
            }
            default -> {}
        }
    }

    static void switchBack(MinecraftClient mc) {
        if (anchorSlot >= 0) mc.player.getInventory().setSelectedSlot(anchorSlot);
    }

    /** true, solange die Mod gleich auf Glowstone wechselt (dann blockt das Mixin ein zweites Anchor). */
    public static boolean isSwitchPending() {
        return enabled && state == State.TO_GLOWSTONE;
    }

    /** true, wenn ein weiterer Glowstone-Klick auf dieses Anchor nur Glowstone verschwenden wuerde. */
    public static boolean blockExtraCharge(BlockPos clicked) {
        if (!enabled || anchorPos == null || !anchorPos.equals(clicked)) return false;
        if (state != State.CHARGING && state != State.TO_BACK) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.world != null && isAnchor(mc) && charges(mc) > 0;
    }

    static boolean isAnchor(MinecraftClient mc) {
        return mc.world.getBlockState(anchorPos).isOf(Blocks.RESPAWN_ANCHOR);
    }

    static int charges(MinecraftClient mc) {
        BlockState s = mc.world.getBlockState(anchorPos);
        return s.isOf(Blocks.RESPAWN_ANCHOR) ? s.get(RespawnAnchorBlock.CHARGES) : 0;
    }

    static int findSlot(MinecraftClient mc, Item item) {
        for (int i = 0; i < 9; i++)
            if (mc.player.getInventory().getStack(i).isOf(item)) return i;
        return -1;
    }
}
