package catalogue.sources;

import java.util.List;

/**
 * Hand-written base class, available as Java source file only (for the end-to-end test of the IncludeSourcesPlugin).
 */
public abstract class AbstractEntity<K extends Comparable<K>>
implements Identifiable {

    public static final int MAX = 10;

    private final String id;

    protected int count, counts[];

    protected AbstractEntity(final String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return this.id;
    }

    public abstract K key();

    public abstract List<? super K> keys();

    public abstract List<? extends K> otherKeys();

    // refers to a type that is not available (neither as source nor at runtime), i.e., the unresolved mapping is used
    public abstract List<? super Unavailable> unavailables();

    public void validate()
    throws EntityException {
        if (this.id == null) {
            throw new EntityException("missing id");
        }
    }

}
