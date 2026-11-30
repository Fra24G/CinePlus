package com.cineplus.cineplusservicioqr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.util.Map;

/**
 * Patron Adapter: traduce la libreria de QR a la interfaz IGeneradorQR.
 *
 * @author Mario Perez
 */
public class GeneradorQR implements IGeneradorQR {

    private static final int TAMANO_MINIMO = 100;
    private static final int TAMANO_MAXIMO = 1000;
    private static final String MENSAJE_ERROR = "No se pudo generar el código QR.";

    /** Genera el QR del contenido y lo devuelve como imagen PNG en bytes. */
    @Override
    public byte[] generarPng(String contenido, int tamanoPx) throws Exception {
        if (contenido == null || contenido.isBlank()
                || tamanoPx < TAMANO_MINIMO || tamanoPx > TAMANO_MAXIMO) {
            throw new Exception(MENSAJE_ERROR);
        }
        try {
            BitMatrix matriz = new QRCodeWriter().encode(contenido.strip(), BarcodeFormat.QR_CODE,
                    tamanoPx, tamanoPx, Map.of(EncodeHintType.CHARACTER_SET, "UTF-8",
                            EncodeHintType.MARGIN, 1));
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return salida.toByteArray();
        } catch (Exception e) {
            throw new Exception(MENSAJE_ERROR, e);
        }
    }
}
