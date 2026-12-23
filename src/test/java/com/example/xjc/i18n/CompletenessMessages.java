package com.example.xjc.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

public enum CompletenessMessages
implements ResourceBundleEntry {

    OPTION_DESCRIPTION, COMPLETE_DESCRIPTION, COMPLETE_JAVADOC, COMPLETE_COMMENT;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(CompletenessMessages.class);

    @Override
    public ResourceBundle bundle() {
        return RB;
    }

}
