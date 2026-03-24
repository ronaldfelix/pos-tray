package org.spx;

import javax.print.*;

public class Printer {

    public static void sendRawToPrinter(String printerName, byte[] bytes) throws Exception {

        PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
        PrintService printer = null;

        for (PrintService s : services) {
            if (s.getName().contains(printerName)) {
                printer = s;
                break;
            }
        }

        if (printer == null) {
            throw new RuntimeException("Impresora no encontrada: " + printerName);
        }

        DocPrintJob job = printer.createPrintJob();
        Doc doc = new SimpleDoc(bytes, DocFlavor.BYTE_ARRAY.AUTOSENSE, null);

        job.print(doc, null);
    }
}

