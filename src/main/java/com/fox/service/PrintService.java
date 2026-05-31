package com.fox.service;

import javafx.print.PrinterJob;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;

public class PrintService {

    public boolean printCard(VBox cardNode) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(cardNode.getScene().getWindow())) {

            double pageLayoutWidth = job.getJobSettings().getPageLayout().getPrintableWidth();
            double scaleX = pageLayoutWidth / cardNode.getBoundsInParent().getWidth();

            Scale scale = new Scale(Math.min(scaleX, 2.0), Math.min(scaleX, 2.0));
            cardNode.getTransforms().add(scale);

            boolean success = job.printPage(cardNode);
            cardNode.getTransforms().remove(scale);

            if (success) {
                job.endJob();
                return true;
            }
        }
        return false;
    }
}