import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Draws app/icon.ico, the same picture as ic_app.xml. Run from the repository root: java tools/icon/Icon.java */
class Icon {
    public static void main(String[] args) throws IOException {
        int[] sizes = {16, 20, 24, 32, 40, 48, 64, 128, 256};
        var pictures = new ArrayList<byte[]>();
        for (int size : sizes) pictures.add(png(size));
        var head = ByteBuffer.allocate(6 + 16 * sizes.length).order(ByteOrder.LITTLE_ENDIAN);
        head.putShort((short) 0).putShort((short) 1).putShort((short) sizes.length);
        int offset = head.capacity();
        for (int i = 0; i < sizes.length; i++) {
            byte side = (byte) sizes[i]; // 256 is written as 0
            head.put(side).put(side).putShort((short) 0).putShort((short) 1).putShort((short) 32);
            head.putInt(pictures.get(i).length).putInt(offset);
            offset += pictures.get(i).length;
        }
        try (var out = Files.newOutputStream(Path.of("app/icon.ico"))) {
            out.write(head.array());
            for (byte[] picture : pictures) out.write(picture);
        }
    }

    static byte[] png(int size) throws IOException {
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(size / 64.0, size / 64.0);
        var tile = new Path2D.Double();
        tile.moveTo(2, 22); tile.curveTo(2, 6, 6, 2, 22, 2);
        tile.lineTo(42, 2); tile.curveTo(58, 2, 62, 6, 62, 22);
        tile.lineTo(62, 42); tile.curveTo(62, 58, 58, 62, 42, 62);
        tile.lineTo(22, 62); tile.curveTo(6, 62, 2, 58, 2, 42);
        tile.closePath();
        g.setColor(new Color(0x3049D1));
        g.fill(tile);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int[][] bars = {{12, 26, 38}, {22, 18, 46}, {32, 10, 54}, {42, 21, 43}, {52, 28, 36}};
        for (int[] b : bars) g.draw(new Line2D.Double(b[0], b[1], b[0], b[2]));
        g.dispose();
        var out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }
}
