package com.axedgaming.leadage.common.network;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Server-safe bridge allowing common block/item code to open client screens
 * without directly referencing client-only classes.
 * Wired on the client during FMLClientSetupEvent.
 */
public final class RadioScreenBridge {

    @FunctionalInterface
    public interface ItemFrequencyOpener {
        void open(InteractionHand hand, int frequency, ItemStack displayItem);
    }

    @FunctionalInterface
    public interface BlockFrequencyOpener {
        void open(BlockPos pos, int frequency, ItemStack displayItem);
    }

    @FunctionalInterface
    public interface AnalyserFrequencyOpener {
        void open(BlockPos pos, int frequency, boolean allFormatting, boolean allContent, ItemStack displayItem);
    }

    @FunctionalInterface
    public interface TicketOpener {
        void open(InteractionHand hand, String currentMessage);
    }

    private static ItemFrequencyOpener itemFrequencyOpener = (h, f, d) -> {};
    private static BlockFrequencyOpener blockFrequencyOpener = (p, f, d) -> {};
    private static AnalyserFrequencyOpener analyserFrequencyOpener = (p, f, af, ac, d) -> {};
    private static TicketOpener ticketOpener = (h, m) -> {};

    private RadioScreenBridge() {}

    public static void setClientOpeners(
            ItemFrequencyOpener itemOpener,
            BlockFrequencyOpener blockOpener,
            AnalyserFrequencyOpener analyserOpener,
            TicketOpener ticketScreenOpener
    ) {
        itemFrequencyOpener = itemOpener;
        blockFrequencyOpener = blockOpener;
        analyserFrequencyOpener = analyserOpener;
        ticketOpener = ticketScreenOpener;
    }

    public static void openItemFrequencyScreen(InteractionHand hand, int frequency, ItemStack displayItem) {
        itemFrequencyOpener.open(hand, frequency, displayItem);
    }

    public static void openBlockFrequencyScreen(BlockPos pos, int frequency, ItemStack displayItem) {
        blockFrequencyOpener.open(pos, frequency, displayItem);
    }

    public static void openAnalyserFrequencyScreen(BlockPos pos, int frequency, boolean allFormatting, boolean allContent, ItemStack displayItem) {
        analyserFrequencyOpener.open(pos, frequency, allFormatting, allContent, displayItem);
    }

    public static void openTicketScreen(InteractionHand hand, String currentMessage) {
        ticketOpener.open(hand, currentMessage);
    }
}
