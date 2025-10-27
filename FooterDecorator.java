
package com.tdmu.phonestore.report;
import java.time.LocalDateTime;
public class FooterDecorator extends ReportDecorator {
    public FooterDecorator(Report inner) { super(inner); }
    @Override public String generate() {
        return inner.generate() + "\nIn lúc: " + LocalDateTime.now();
    }
}
