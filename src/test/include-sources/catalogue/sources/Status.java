package catalogue.sources;

/**
 * Hand-written enum, available as Java source file only (for the end-to-end test of the IncludeSourcesPlugin).
 */
public enum Status {

    ACTIVE,
    INACTIVE {
        @Override
        public boolean isFinal() {
            return true;
        }
    };

    public boolean isFinal() {
        return false;
    }

}
