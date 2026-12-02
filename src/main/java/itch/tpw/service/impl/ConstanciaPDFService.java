package itch.tpw.service.impl;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;

import itch.tpw.client.EventoClient;
import itch.tpw.client.UsuarioClient;
import itch.tpw.dto.EventoDto;
import itch.tpw.dto.UsuarioDto;
import itch.tpw.entity.Constancia;
import itch.tpw.repository.ConstanciaRepository;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ConstanciaPDFService {

    private ConstanciaRepository constanciaRepository;
    private EventoClient eventoClient;
    private UsuarioClient usuarioClient;

    //colores del diseño
    private static final Color AZUL = new Color(0x1F, 0x2A, 0x5C);
    private static final Color DORADO = new Color(0xC9, 0xA2, 0x4D);
    private static final Color AZUL_CLARO = new Color(0x4A, 0x7F, 0xB5);

    //generar el pdf buscando la constancia por id
    public byte[] generarPdfPorId(Long id) {
        Constancia constancia = constanciaRepository.findByIdAndEstatus(id, 1).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La constancia no existe con el ID: " + id));
        return generarPdf(constancia);
    }

    //generar el pdf buscando la constancia por folio
    public byte[] generarPdfPorFolio(String folio) {
        Constancia constancia = constanciaRepository
                .findByFolioUnicoAndEstatus(folio.trim().toUpperCase(), 1).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe una constancia vigente con el folio: " + folio));
        return generarPdf(constancia);
    }

    private byte[] generarPdf(Constancia constancia) {
        //datos de los otros microservicios
        EventoDto evento = eventoClient.obtenerEvento(constancia.getEventoId());
        UsuarioDto usuario = usuarioClient.obtenerUsuario(constancia.getEstudianteId());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Rectangle pagina = PageSize.LETTER.rotate(); //horizontal
        Document doc = new Document(pagina, 0, 0, 0, 0);
        PdfWriter writer = PdfWriter.getInstance(doc, out);
        doc.open();

        PdfContentByte cb = writer.getDirectContent();
        float w = pagina.getWidth();
        float h = pagina.getHeight();
        float cx = w / 2;

        //doble marco azul
        dibujarMarco(cb, w, h);

        //logos opcionales: izquierda logo.png, derecha logo2.png (src/main/resources/static/img)
        agregarLogo(cb, "/static/img/logo-tec.png", 95, h - 150, 85);
        agregarLogo(cb, "/static/img/logo-chilpo.png", w - 180, h - 150, 85);

        Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 54, AZUL);
        Font fSub = FontFactory.getFont(FontFactory.TIMES_ROMAN, 17, AZUL_CLARO);
        Font fCuerpo = FontFactory.getFont(FontFactory.TIMES_ROMAN, 13, AZUL);
        Font fEvento = FontFactory.getFont(FontFactory.TIMES_ITALIC, 15, AZUL);
        Font fFirma = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f, AZUL);
        Font fCargo = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10, AZUL);
        Font fPie = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10, AZUL_CLARO);

        //titulo y textos segun la plantilla
        String titulo;
        String subtitulo;
        String motivo;
        String detalle = "";
        switch (constancia.getPlantillaUsada()) {
            case PONENTE:
                titulo = "CONSTANCIA";
                subtitulo = "de Ponente";
                motivo = "El Instituto Tecnológico de Chilpancingo otorga la presente constancia "
                        + "por su valiosa participación como ponente en el evento:";
                break;
            case RECONOCIMIENTO:
                titulo = "RECONOCIMIENTO";
                subtitulo = "a la Organización";
                motivo = "El Instituto Tecnológico de Chilpancingo otorga el presente reconocimiento "
                        + "por su destacada labor en la organización del evento:";
                break;
            default:
                titulo = "CONSTANCIA";
                subtitulo = "de Participación";
                motivo = "El Instituto Tecnológico de Chilpancingo otorga la presente constancia "
                        + "por su participación como asistente en el evento:";
                if (usuario.getNumeroControl() != null) {
                    detalle = "Número de control: " + usuario.getNumeroControl();
                }
                if (constancia.getPorcentajeAsistencia() != null) {
                    detalle += (detalle.isEmpty() ? "" : "   |   ")
                            + "Asistencia: " + constancia.getPorcentajeAsistencia().intValue() + "%";
                }
        }

        //linea dorada corta arriba
        linea(cb, cx - 60, h - 62, cx + 60, h - 62, DORADO, 1f);

        texto(cb, titulo, fTitulo, cx, h - 135, Element.ALIGN_CENTER);
        texto(cb, subtitulo + "  ·  Coordinación de Eventos", fSub, cx, h - 165, Element.ALIGN_CENTER);

        //nombre entre dos lineas doradas
        linea(cb, cx - 250, h - 185, cx + 250, h - 185, DORADO, 0.8f);
        String nombre = (usuario.getNombre() + " " + usuario.getApellidos()).toUpperCase();
        texto(cb, nombre, fuenteNombre(nombre, 520), cx, h - 222, Element.ALIGN_CENTER);
        linea(cb, cx - 250, h - 240, cx + 250, h - 240, DORADO, 0.8f);

        //cuerpo
        ColumnText col = new ColumnText(cb);
        Paragraph p = new Paragraph(motivo, fCuerpo);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setLeading(17);
        col.addElement(p);
        Paragraph pe = new Paragraph("\"" + evento.getTitulo() + "\"", fEvento);
        pe.setAlignment(Element.ALIGN_CENTER);
        pe.setSpacingBefore(4);
        col.addElement(pe);
        if (!detalle.isEmpty()) {
            Paragraph pd = new Paragraph(detalle, fCuerpo);
            pd.setAlignment(Element.ALIGN_CENTER);
            pd.setSpacingBefore(4);
            col.addElement(pd);
        }
        col.setSimpleColumn(cx - 240, h - 350, cx + 240, h - 255);
        try {
            col.go();
        } catch (DocumentException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al generar el PDF");
        }

        //firmas
        float yFirma = 165;
        firma(cb, cx - 200, yFirma, "/static/img/firma1.png",
                "COORDINACIÓN DE EVENTOS", "Responsable del evento", fFirma, fCargo);
        firma(cb, cx + 200, yFirma, "/static/img/firma2.png",
                "DIRECCIÓN", "Instituto Tecnológico de Chilpancingo", fFirma, fCargo);

        //pie: lugar, fecha y folio
        String fecha = constancia.getFechaEmision()
                .format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.of("es", "MX")));
        texto(cb, "Chilpancingo, Guerrero  |  " + fecha, fPie, cx, 100, Element.ALIGN_CENTER);
        texto(cb, "Folio: " + constancia.getFolioUnico(),
                FontFactory.getFont(FontFactory.HELVETICA, 7.5f, AZUL_CLARO), w - 52, 50, Element.ALIGN_RIGHT);

        doc.close();
        return out.toByteArray();
    }

    //marco doble: linea exterior azul, linea interior celeste y una barra azul
    private void dibujarMarco(PdfContentByte cb, float w, float h) {
        cb.setColorStroke(AZUL);
        cb.setLineWidth(1.2f);
        cb.rectangle(22, 22, w - 44, h - 44);
        cb.stroke();
        cb.setLineWidth(0.6f);
        cb.rectangle(27, 27, w - 54, h - 54);
        cb.stroke();
        cb.setColorStroke(AZUL_CLARO);
        cb.setLineWidth(2.5f);
        cb.rectangle(34, 34, w - 68, h - 68);
        cb.stroke();
        cb.setColorStroke(AZUL);
        cb.setLineWidth(0.6f);
        cb.rectangle(38, 38, w - 76, h - 76);
        cb.stroke();
    }

    private void linea(PdfContentByte cb, float x1, float y1, float x2, float y2, Color color, float grosor) {
        cb.setColorStroke(color);
        cb.setLineWidth(grosor);
        cb.moveTo(x1, y1);
        cb.lineTo(x2, y2);
        cb.stroke();
    }

  //si existe la imagen de la firma (png con fondo transparente) se pone encima de la linea
    private void firma(PdfContentByte cb, float x, float y, String rutaFirma,
            String nombre, String cargo, Font fNombre, Font fCargo) {
        try (InputStream in = getClass().getResourceAsStream(rutaFirma)) {
            if (in != null) {
                Image img = Image.getInstance(in.readAllBytes());
                img.scaleToFit(160, 55);
                img.setAbsolutePosition(x - img.getScaledWidth() / 2, y - 6);
                cb.addImage(img);
            }
        } catch (Exception e) {
            //sin imagen de firma
        }
        linea(cb, x - 110, y, x + 110, y, AZUL, 0.8f);
        texto(cb, nombre, fNombre, x, y - 14, Element.ALIGN_CENTER);
        texto(cb, cargo, fCargo, x, y - 27, Element.ALIGN_CENTER);
    }
    private void texto(PdfContentByte cb, String t, Font f, float x, float y, int alineacion) {
        ColumnText.showTextAligned(cb, alineacion, new Phrase(t, f), x, y, 0);
    }

    //nombre en negritas; se achica si no cabe
    private Font fuenteNombre(String nombre, float anchoMax) {
        float size = 28;
        Font f = FontFactory.getFont(FontFactory.HELVETICA_BOLD, size, AZUL);
        BaseFont base = f.getCalculatedBaseFont(false);
        while (size > 16 && base.getWidthPoint(nombre, size) > anchoMax) {
            size -= 1;
        }
        f.setSize(size);
        return f;
    }

    private void agregarLogo(PdfContentByte cb, String ruta, float x, float y, float tam) {
        try (InputStream in = getClass().getResourceAsStream(ruta)) {
            if (in == null) {
                return;
            }
            Image logo = Image.getInstance(in.readAllBytes());
            logo.scaleToFit(tam, tam);
            logo.setAbsolutePosition(x, y);
            cb.addImage(logo);
        } catch (Exception e) {
            //sin logo
        }
    }
}
