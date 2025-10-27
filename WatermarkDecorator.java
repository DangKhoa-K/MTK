
package com.tdmu.phonestore.report;
public class WatermarkDecorator extends ReportDecorator {
    public WatermarkDecorator(Report inner) { super(inner); }
    @Override public String generate() {
        return inner.generate() + "\n-- Được tạo bởi PhoneStoreManager --";
    }
}
