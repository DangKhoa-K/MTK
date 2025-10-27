
package com.tdmu.phonestore.report;

import com.tdmu.phonestore.app.AppConfig;

public class HeaderDecorator extends ReportDecorator {
    public HeaderDecorator(Report inner) { super(inner); }
    @Override public String generate() {
        return "=== " + AppConfig.getInstance().getShopName() + " ===\n\n" + inner.generate();
    }
}
