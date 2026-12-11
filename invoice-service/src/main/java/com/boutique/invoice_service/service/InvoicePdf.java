package com.boutique.invoice_service.service;
import com.boutique.invoice_service.entity.Invoice;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Small one-page PDF generator using standard PDF fonts and no extra Maven dependency.
public final class InvoicePdf {
    private InvoicePdf() {}
    public static byte[] render(Invoice i) {
        StringBuilder content = new StringBuilder();
        content.append("0.08 0.16 0.27 rg 0 710 595 132 re f\n");
        text(content, 42, 785, 26, "NOVA Commerce Studio", true, true);
        text(content, 42, 750, 15, "FACTURE - DEMONSTRATION", true, true);
        text(content, 42, 675, 20, i.getNumber(), true, false);
        text(content, 42, 647, 11, "Date : " + i.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), false, false);
        text(content, 42, 620, 11, "Commande #" + i.getOrderId() + "  |  Client #" + i.getCustomerId(), false, false);
        text(content, 42, 586, 12, "CLIENT", true, false);
        lines(content, 42, 565, i.getCustomerName());
        content.append("0.90 0.94 0.97 rg 42 460 511 36 re f\n");
        text(content, 54, 473, 12, "PRODUIT #" + i.getProductId(), true, false);
        lines(content, 54, 435, i.getProductName());
        text(content, 54, 351, 12, "Quantite : " + i.getQuantity(), false, false);
        content.append("0.08 0.16 0.27 rg 42 238 511 74 re f\n");
        text(content, 56, 286, 12, "TOTAL - DZD", true, true);
        text(content, 56, 252, 24, i.getAmount().toPlainString() + " DZD", true, true);
        text(content, 42, 200, 12, "Paiement simule : accepte", true, false);
        text(content, 42, 80, 10, "Projet universitaire - aucun paiement bancaire reel.", false, false);
        text(content, 42, 64, 10, "Document de demonstration, sans valeur fiscale.", false, false);
        byte[] stream = bytes(content.toString());
        String[] objects = {
            "<< /Type /Catalog /Pages 2 0 R >>",
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>",
            "<< /Length " + stream.length + " >>\nstream\n" + content + "endstream"
        };
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(bytes("%PDF-1.4\n"));
        int[] offsets = new int[objects.length + 1];
        for (int n = 1; n <= objects.length; n++) {
            offsets[n] = out.size();
            out.writeBytes(bytes(n + " 0 obj\n" + objects[n-1] + "\nendobj\n"));
        }
        int xref = out.size();
        out.writeBytes(bytes("xref\n0 " + offsets.length + "\n0000000000 65535 f \n"));
        for (int n = 1; n < offsets.length; n++)
            out.writeBytes(bytes(String.format(Locale.ROOT, "%010d 00000 n \n", offsets[n])));
        out.writeBytes(bytes("trailer\n<< /Size " + offsets.length + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n"));
        return out.toByteArray();
    }
    private static byte[] bytes(String value) { return value.getBytes(StandardCharsets.ISO_8859_1); }
    private static String printable(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }
    private static void lines(StringBuilder b, int x, int y, String value) {
        String s = printable(value);
        if (s.length() > 168) s = s.substring(0, 165) + "...";
        for (int pos = 0; pos < s.length(); pos += 56)
            text(b, x, y - (pos / 56) * 16, 11, s.substring(pos, Math.min(pos + 56, s.length())), false, false);
    }
    private static void text(StringBuilder b, int x, int y, int size, String value, boolean bold, boolean white) {
        String escaped = printable(value).replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        b.append(white ? "1 1 1 rg " : "0.08 0.16 0.27 rg ");
        b.append("BT /").append(bold ? "F2" : "F1").append(' ').append(size).append(" Tf ")
                .append(x).append(' ').append(y).append(" Td (").append(escaped).append(") Tj ET\n");
    }
}