package com.shiplico;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/** One page of a list. A "for" goes through this page, then asks for the next ones. */
public final class Page<T> implements Iterable<T> {
    private final List<T> items;
    private final int totalItems;
    private final @Nullable Supplier<Page<T>> next;

    Page(List<T> items, int totalItems, @Nullable Supplier<Page<T>> next) {
        this.items = List.copyOf(items);
        this.totalItems = totalItems;
        this.next = next;
    }

    /** The items of this page only. */
    public List<T> items() {
        return items;
    }

    /** The number of items in all the pages. */
    public int totalItems() {
        return totalItems;
    }

    public Optional<Page<T>> next() {
        return Optional.ofNullable(next).map(Supplier::get);
    }

    /** The items of this page and of the next ones. */
    public Stream<T> stream() {
        return Stream.iterate(Optional.of(this), Optional::isPresent, page -> page.flatMap(Page::next))
                .flatMap(page -> page.orElseThrow().items().stream());
    }

    @Override
    public Iterator<T> iterator() {
        return stream().iterator();
    }
}
