
package com.tdmu.phonestore.report;
public abstract class ReportDecorator implements Report {
    protected final Report inner;
    protected ReportDecorator(Report inner) { this.inner = inner; }
}
