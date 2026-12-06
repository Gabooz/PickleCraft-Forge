package io.github.gabooz.picklecraft.trade;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

final class TradeBulletinNetwork {
    private record Profile(TradeReputation.Specialty specialty) {}
    private record Newspaper(List<WorkshopNews.Story> stories) {}
    private static final SimpleChannel CHANNEL = ChannelBuilder.named("picklecraft:trade_bulletin")
        .networkProtocolVersion(1).simpleChannel();

    private TradeBulletinNetwork() {}

    static void register() {
        CHANNEL.messageBuilder(Profile.class, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((message, buffer) -> buffer.writeEnum(message.specialty()))
            .decoder(buffer -> new Profile(buffer.readEnum(TradeReputation.Specialty.class)))
            .consumerMainThread((message, context) ->
                io.github.gabooz.picklecraft.client.TradeReputationClient.receive(message.specialty())).add();
        CHANNEL.messageBuilder(Newspaper.class, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((message, buffer) -> {
                buffer.writeVarInt(message.stories().size());
                for (var story : message.stories()) {
                    buffer.writeUtf(story.headline(), 100);
                    buffer.writeUtf(story.body(), 300);
                }
            })
            .decoder(buffer -> {
                int size = buffer.readVarInt();
                if (size < 1 || size > 12) throw new IllegalArgumentException("Invalid newspaper page count");
                var stories = new ArrayList<WorkshopNews.Story>();
                for (int i = 0; i < size; i++) stories.add(new WorkshopNews.Story(buffer.readUtf(100), buffer.readUtf(300)));
                return new Newspaper(List.copyOf(stories));
            })
            .consumerMainThread((message, context) -> io.github.gabooz.picklecraft.client.TradeReputationClient.openNews(
                message.stories().stream().<net.minecraft.network.chat.Component>map(story -> net.minecraft.network.chat.Component.literal(story.headline())
                    .withStyle(net.minecraft.ChatFormatting.BOLD).append(net.minecraft.network.chat.Component.literal(
                        "\n\n" + story.body()).withStyle(style -> style.withBold(false)))).toList())).add();
    }

    static void sendSpecialty(ServerPlayer player, TradeReputation.Specialty specialty) {
        CHANNEL.send(new Profile(specialty), PacketDistributor.PLAYER.with(player));
    }

    static void sendNews(ServerPlayer player) {
        CHANNEL.send(new Newspaper(WorkshopNews.get(player).edition()), PacketDistributor.PLAYER.with(player));
    }
}
