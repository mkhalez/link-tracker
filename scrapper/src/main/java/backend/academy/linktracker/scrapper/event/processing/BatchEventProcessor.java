package backend.academy.linktracker.scrapper.event.processing;

public interface BatchEventProcessor {
    boolean processNextBatch();
}
