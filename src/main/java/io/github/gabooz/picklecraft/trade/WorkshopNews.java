package io.github.gabooz.picklecraft.trade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** The paper belongs to the save and keeps a small, newest-first edition. */
final class WorkshopNews extends SavedData {
    private static final int PAGE_LIMIT = 12;
    record Story(String headline, String body) {
        static final Codec<Story> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("headline").forGetter(Story::headline),
            Codec.STRING.fieldOf("body").forGetter(Story::body)
        ).apply(instance, Story::new));
    }

    private static final Codec<WorkshopNews> CODEC = Story.CODEC.listOf()
        .xmap(WorkshopNews::new, news -> List.copyOf(news.stories));
    private static final SavedDataType<WorkshopNews> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("picklecraft", "workshop_news"), () -> new WorkshopNews(List.of()), CODEC, null);
    private final ArrayList<Story> stories;

    private WorkshopNews(List<Story> published) {
        stories = new ArrayList<>(published.subList(0, Math.min(published.size(), PAGE_LIMIT)));
    }

    static WorkshopNews get(ServerPlayer player) {
        return player.level().getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    void publish(String headline, String body) {
        stories.addFirst(new Story(headline, body));
        if (stories.size() > PAGE_LIMIT) stories.removeLast();
        setDirty();
    }

    List<Story> edition() {
        return stories.isEmpty() ? List.of(new Story("THE PICKLECRAFT POST", "Quiet today. Try surprising a seasonal trader."))
            : List.copyOf(stories);
    }
}
