package app.model;

/**
 * File (picture or video) attached to a record of the shelter, stored at {@code path}.
 */
public class Attachment {

    public int id;

    public String path;

    public MediaType mediaType;

    /**
     * Default constructor
     */
    public Attachment() {
    }
}
