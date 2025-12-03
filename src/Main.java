import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;

public class Main {
    private static float[][] zBuffer;
    private static BufferedImage texture;
    private static ArrayList<float[]> vertexNormals;

    // Параметры изображения
    private static int imgWidth = 4000, imgHeight = 4000;
    private static float aX = 9000f, aY = 9000f;
    private static float projU0 = imgWidth / 2f, projV0 = imgHeight / 2f;

    private static final float AMBIENT = 0.18f;

    public static void main(String[] args) throws IOException {
        BufferedImage img = new BufferedImage(imgWidth, imgHeight, BufferedImage.TYPE_INT_RGB);
        zBuffer = new float[imgWidth][imgHeight];
        initializeZBuffer();

        String model1 = "Borderlands cosplay-obj.obj";
        String tex1 = "Borderlands cosplay-obj_0.jpg";
        Quaternion rot1 = Quaternion.fromEulerAngles((float)Math.toRadians(270), (float)Math.toRadians(180), (float)Math.toRadians(0));
        float[] trans1 = new float[]{0f, -800f, 15000f};
        float scale1 = 1f;
        float[] light1 = normalize(new float[]{100, 10, -100});
        renderModelOnImage(model1, tex1, img, rot1, trans1, scale1, light1);

        String model2 = "frog.obj";
        String tex2 = "frog.jpg";
        Quaternion rot2 = Quaternion.fromEulerAngles((float)Math.toRadians(270), (float)Math.toRadians(180), (float)Math.toRadians(0));
        float[] trans2 = new float[]{10f, -2f, 70f};
        float scale2 = 1.2f;
        float[] light2 = normalize(new float[]{100, 10, -100});
        renderModelOnImage(model2, tex2, img, rot2, trans2, scale2, light2);

        String model22 = "frog.obj";
        String tex22 = "frog.jpg";
        Quaternion rot22 = Quaternion.fromEulerAngles((float)Math.toRadians(270), (float)Math.toRadians(180), (float)Math.toRadians(0));
        float[] trans22 = new float[]{-10f, -2f, 70f};
        float scale22 = 1.2f;
        float[] light22 = normalize(new float[]{100, 10, -100});
        renderModelOnImage(model22, tex22, img, rot22, trans22, scale22, light22);

        for (int i = 0; i <= 360; i += 30) {
            String model3 = "frog.obj";
            String tex3 = "frog.jpg";
            Quaternion rot3 = Quaternion.fromEulerAngles((float) Math.toRadians(i), (float) Math.toRadians(90), (float) Math.toRadians(0));
            float[] trans3 = new float[]{10f, 0f, 70f};
            float scale3 = 1.2f;
            float[] light3 = normalize(new float[]{100, 10, -100});
            renderModelOnImage(model3, tex3, img, rot3, trans3, scale3, light3);
        }

        for (int i = 0; i <= 360; i += 30) {
            String model3 = "frog.obj";
            String tex3 = "frog.jpg";
            Quaternion rot3 = Quaternion.fromEulerAngles((float) Math.toRadians(i), (float) Math.toRadians(90), (float) Math.toRadians(0));
            float[] trans3 = new float[]{-10f, 0f, 70f};
            float scale3 = 1.2f;
            float[] light3 = normalize(new float[]{100, 10, -100});
            renderModelOnImage(model3, tex3, img, rot3, trans3, scale3, light3);
        }

        for (int i = 0; i <= 360; i += 30) {
            String model3 = "frog.obj";
            String tex3 = "frog.jpg";
            Quaternion rot3 = Quaternion.fromEulerAngles((float) Math.toRadians(i), (float) Math.toRadians(90), (float) Math.toRadians(0));
            float[] trans3 = new float[]{0f, 10f, 70f};
            float scale3 = 1.2f;
            float[] light3 = normalize(new float[]{100, 10, -100});
            renderModelOnImage(model3, tex3, img, rot3, trans3, scale3, light3);
        }

        for (int i = 0; i <= 360; i += 30) {
            String model3 = "frog.obj";
            String tex3 = "frog.jpg";
            Quaternion rot3 = Quaternion.fromEulerAngles((float) Math.toRadians(i), (float) Math.toRadians(90), (float) Math.toRadians(0));
            float[] trans3 = new float[]{0f, -10f, 70f};
            float scale3 = 1.2f;
            float[] light3 = normalize(new float[]{100, 10, -100});
            renderModelOnImage(model3, tex3, img, rot3, trans3, scale3, light3);
        }

        File save = new File("model.png");
        ImageIO.write(flipImageVertically(img), "png", save);
    }

    public static void renderModelOnImage(String modelFile,
                                          String textureFile,
                                          BufferedImage img,
                                          Quaternion rotation,
                                          float[] translation,
                                          float scale,
                                          float[] lightDir) throws IOException {

        ArrayList<float[]> vertices = new ArrayList<>();
        ArrayList<float[]> textureCoords = new ArrayList<>();
        ArrayList<float[]> vertexNormalsFromFile = new ArrayList<>();
        ArrayList<int[]> faces = new ArrayList<>();
        ArrayList<int[]> textureIndices = new ArrayList<>();
        ArrayList<int[]> normalIndices = new ArrayList<>();

        // Текстура (если задана)
        if (textureFile == null) {
            texture = null;
        } else {
            try {
                texture = ImageIO.read(new File(textureFile));
            } catch (Exception e) {
                System.out.println("Не удалось загрузить текстуру: \"" + textureFile + "\". \nБудет отрисовано без текстуры.");
                texture = null;
            }
        }

        // Загружаем модель
        loadModel(modelFile, vertices, textureCoords, vertexNormalsFromFile, faces, textureIndices, normalIndices);

        // Преобразуем вершины (масштаб, поворот, сдвиг)
        ArrayList<float[]> transformedVertices = applyTransformations(vertices, rotation, translation, scale);

        // Нормали:
        if (!vertexNormalsFromFile.isEmpty()) {
            ArrayList<float[]> rotatedNormals = new ArrayList<>(vertexNormalsFromFile.size());
            for (float[] n : vertexNormalsFromFile) {
                float[] rn = rotation.rotateVector(n);
                rn = normalize(rn);
                rotatedNormals.add(rn);
            }
            vertexNormals = rotatedNormals;
            vertexNormalsFromFile.clear();
            vertexNormalsFromFile.addAll(rotatedNormals);
        } else {
            vertexNormals = calculateVertexNormals(transformedVertices, faces, vertexNormalsFromFile, normalIndices);
        }

        float[] light = normalize(lightDir);

        renderFaces(img, transformedVertices, faces, textureCoords, textureIndices, normalIndices, vertexNormalsFromFile, vertexNormals, light);
    }

    static class Quaternion {
        float w, x, y, z;
        public Quaternion(float w, float x, float y, float z) {
            this.w=w; this.x=x; this.y=y; this.z=z;
        }

        public static Quaternion fromEulerAngles(float a, float b, float g) {
            float cosA = (float)Math.cos(a/2), sinA = (float)Math.sin(a/2);
            float cosB = (float)Math.cos(b/2), sinB = (float)Math.sin(b/2);
            float cosG = (float)Math.cos(g/2), sinG = (float)Math.sin(g/2);
            float w = cosA*cosB*cosG + sinA*sinB*sinG;
            float x = sinA*cosB*cosG - cosA*sinB*sinG;
            float y = cosA*sinB*cosG + sinA*cosB*sinG;
            float z = cosA*cosB*sinG - sinA*sinB*cosG;
            return new Quaternion(w,x,y,z).normalize();
        }

        public Quaternion normalize() {
            float n = (float)Math.sqrt(w*w + x*x + y*y + z*z);
            if (n < 1e-8) return this;
            return new Quaternion(w/n, x/n, y/n, z/n);
        }

        public Quaternion conjugate() {
            return new Quaternion(w,-x,-y,-z);
        }

        public Quaternion multiply(Quaternion o) {
            float nw = w*o.w - x*o.x - y*o.y - z*o.z;
            float nx = w*o.x + x*o.w + y*o.z - z*o.y;
            float ny = w*o.y - x*o.z + y*o.w + z*o.x;
            float nz = w*o.z + x*o.y - y*o.x + z*o.w;
            return new Quaternion(nw,nx,ny,nz);
        }

        public float[] rotateVector(float[] v) {
            Quaternion vec = new Quaternion(0,v[0],v[1],v[2]);
            Quaternion res = this.multiply(vec).multiply(this.conjugate());
            return new float[]{res.x,res.y,res.z};
        }
    }

    // Парсер OBJ
    public static void loadModel(String filename,
                                 ArrayList<float[]> vertices,
                                 ArrayList<float[]> textureCoords,
                                 ArrayList<float[]> vertexNormalsFromFile,
                                 ArrayList<int[]> faces,
                                 ArrayList<int[]> textureIndices,
                                 ArrayList<int[]> normalIndices) throws IOException {

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split("\\s+");
            switch (parts[0]) {
                case "v":
                    if (parts.length >= 4)
                        vertices.add(new float[]{Float.parseFloat(parts[1]), Float.parseFloat(parts[2]), Float.parseFloat(parts[3])});
                    break;
                case "vt":
                    if (parts.length >= 3)
                        textureCoords.add(new float[]{Float.parseFloat(parts[1]), Float.parseFloat(parts[2])});
                    break;
                case "vn":
                    if (parts.length >= 4)
                        vertexNormalsFromFile.add(new float[]{Float.parseFloat(parts[1]), Float.parseFloat(parts[2]), Float.parseFloat(parts[3])});
                    break;
                case "f":
                    processFace(parts, faces, textureIndices, normalIndices);
                    break;
                default:
            }
        }
        br.close();
    }

    public static void processFace(String[] parts,
                                   ArrayList<int[]> faces,
                                   ArrayList<int[]> textureIndices,
                                   ArrayList<int[]> normalIndices) {
        int vCount = parts.length - 1;
        if (vCount < 3) return;
        int[] face = new int[vCount];
        int[] tex = new int[vCount];
        int[] nor = new int[vCount];

        for (int i = 1; i < parts.length; i++) {
            String[] sub = parts[i].split("/");
            face[i-1] = Integer.parseInt(sub[0]) - 1;
            tex[i-1] = (sub.length > 1 && !sub[1].isEmpty()) ? Integer.parseInt(sub[1]) - 1 : -1;
            nor[i-1] = (sub.length > 2 && !sub[2].isEmpty()) ? Integer.parseInt(sub[2]) - 1 : -1;
        }

        for (int i = 1; i < vCount - 1; i++) {
            faces.add(new int[]{face[0], face[i], face[i+1]});
            textureIndices.add(new int[]{tex[0], tex[i], tex[i+1]});
            normalIndices.add(new int[]{nor[0], nor[i], nor[i+1]});
        }
    }

    public static ArrayList<float[]> applyTransformations(ArrayList<float[]> vertices,
                                                          Quaternion rotation,
                                                          float[] translation,
                                                          float scale) {
        ArrayList<float[]> out = new ArrayList<>(vertices.size());
        for (float[] v : vertices) {
            float[] s = new float[]{v[0]*scale, v[1]*scale, v[2]*scale};
            float[] r = rotation.rotateVector(s);
            float z = r[2] + translation[2];
            if (z < 1e-4f) z = 1e-4f;
            out.add(new float[]{r[0] + translation[0], r[1] + translation[1], z});
        }
        return out;
    }

    public static void renderFaces(BufferedImage img,
                                   ArrayList<float[]> transformedVertices,
                                   ArrayList<int[]> faces,
                                   ArrayList<float[]> textureCoords,
                                   ArrayList<int[]> textureIndices,
                                   ArrayList<int[]> normalIndices,
                                   ArrayList<float[]> vertexNormalsFromFile,
                                   ArrayList<float[]> vertexNormals,
                                   float[] lightDir) {

        for (int fi = 0; fi < faces.size(); fi++) {
            int[] face = faces.get(fi);
            if (face.length < 3) continue;

            float[] v0 = safeGet(transformedVertices, face[0]);
            float[] v1 = safeGet(transformedVertices, face[1]);
            float[] v2 = safeGet(transformedVertices, face[2]);
            if (v0 == null || v1 == null || v2 == null) continue;

            float[] screen0 = projectiveTransform(v0, aX, aY, projU0, projV0);
            float[] screen1 = projectiveTransform(v1, aX, aY, projU0, projV0);
            float[] screen2 = projectiveTransform(v2, aX, aY, projU0, projV0);

            if (!isValidScreen(screen0) || !isValidScreen(screen1) || !isValidScreen(screen2)) continue;

            float[] faceNormal = calculateNormal(v0, v1, v2);
            faceNormal = normalize(faceNormal);

            boolean usedTexturing = false;
            if (texture != null && textureIndices.size() > fi) {
                int[] tidx = textureIndices.get(fi);
                if (tidx != null && tidx.length >= 3 && tidx[0] >= 0 && tidx[1] >= 0 && tidx[2] >= 0 && textureCoords.size() > 0) {
                    float[] t0 = safeGet(textureCoords, tidx[0]);
                    float[] t1 = safeGet(textureCoords, tidx[1]);
                    float[] t2 = safeGet(textureCoords, tidx[2]);
                    if (t0 != null && t1 != null && t2 != null) {
                        float cosThetaFace = Math.max(0f, dotProduct(faceNormal, normalize(lightDir)));
                        float intensityFace = AMBIENT + (1f - AMBIENT) * cosThetaFace;
                        drawTexturedTriangle(img,
                                screen0[0], screen0[1], v0[2],
                                screen1[0], screen1[1], v1[2],
                                screen2[0], screen2[1], v2[2],
                                t0, t1, t2, intensityFace);
                        usedTexturing = true;
                    }
                }
            }

            if (usedTexturing) continue;

            // Затенение Гуро
            float[] n0 = getVertexNormal(face[0], vertexNormalsFromFile, normalIndices, fi, 0, vertexNormals);
            float[] n1 = getVertexNormal(face[1], vertexNormalsFromFile, normalIndices, fi, 1, vertexNormals);
            float[] n2 = getVertexNormal(face[2], vertexNormalsFromFile, normalIndices, fi, 2, vertexNormals);

            n0 = normalize(n0); n1 = normalize(n1); n2 = normalize(n2);

            float d0 = Math.max(0f, dotProduct(n0, normalize(lightDir)));
            float d1 = Math.max(0f, dotProduct(n1, normalize(lightDir)));
            float d2 = Math.max(0f, dotProduct(n2, normalize(lightDir)));

            float i0 = AMBIENT + (1f - AMBIENT) * d0;
            float i1 = AMBIENT + (1f - AMBIENT) * d1;
            float i2 = AMBIENT + (1f - AMBIENT) * d2;

            drawGouraudTriangle(img,
                    screen0[0], screen0[1], v0[2],
                    screen1[0], screen1[1], v1[2],
                    screen2[0], screen2[1], v2[2],
                    i0, i1, i2);
        }
    }

    public static float[] getVertexNormal(int vertexIndex,
                                          ArrayList<float[]> vertexNormalsFromFile,
                                          ArrayList<int[]> normalIndices,
                                          int faceIndex,
                                          int vertexInFace,
                                          ArrayList<float[]> vertexNormals) {

        if (vertexNormalsFromFile != null && !vertexNormalsFromFile.isEmpty() && normalIndices.size() > faceIndex) {
            int[] nidx = normalIndices.get(faceIndex);
            if (nidx != null && vertexInFace < nidx.length) {
                int ni = nidx[vertexInFace];
                if (ni >= 0 && ni < vertexNormalsFromFile.size()) {
                    return vertexNormalsFromFile.get(ni);
                }
            }
        }

        if (vertexNormals != null && vertexIndex >= 0 && vertexIndex < vertexNormals.size()) {
            return vertexNormals.get(vertexIndex);
        }

        return new float[]{0f, 0f, 1f};
    }

    public static ArrayList<float[]> calculateVertexNormals(ArrayList<float[]> vertices,
                                                            ArrayList<int[]> faces,
                                                            ArrayList<float[]> vertexNormalsFromFile,
                                                            ArrayList<int[]> normalIndices) {
        if (vertexNormalsFromFile != null && !vertexNormalsFromFile.isEmpty()) {
            return new ArrayList<>(vertexNormalsFromFile);
        }

        ArrayList<float[]> normals = new ArrayList<>(vertices.size());
        for (int i = 0; i < vertices.size(); i++) normals.add(new float[]{0f, 0f, 0f});

        for (int[] face : faces) {
            if (face.length < 3) continue;
            float[] v0 = safeGet(vertices, face[0]);
            float[] v1 = safeGet(vertices, face[1]);
            float[] v2 = safeGet(vertices, face[2]);
            if (v0 == null || v1 == null || v2 == null) continue;
            float[] fn = normalize(calculateNormal(v0, v1, v2));
            for (int idx : face) {
                float[] cur = normals.get(idx);
                cur[0] += fn[0]; cur[1] += fn[1]; cur[2] += fn[2];
            }
        }

        for (int i = 0; i < normals.size(); i++) normals.set(i, normalize(normals.get(i)));
        return normals;
    }

    public static void drawGouraudTriangle(BufferedImage img,
                                           float x0, float y0, float z0,
                                           float x1, float y1, float z1,
                                           float x2, float y2, float z2,
                                           float i0, float i1, float i2) {

        int xmin = (int)Math.max(0, Math.floor(Math.min(x0, Math.min(x1, x2))));
        int xmax = (int)Math.min(img.getWidth() - 1, Math.ceil(Math.max(x0, Math.max(x1, x2))));
        int ymin = (int)Math.max(0, Math.floor(Math.min(y0, Math.min(y1, y2))));
        int ymax = (int)Math.min(img.getHeight() - 1, Math.ceil(Math.max(y0, Math.max(y1, y2))));

        for (int y = ymin; y <= ymax; y++) {
            for (int x = xmin; x <= xmax; x++) {
                float[] bary = barycentricCoords(x + 0.5f, y + 0.5f, x0, y0, x1, y1, x2, y2);
                if (bary[0] >= -1e-6 && bary[1] >= -1e-6 && bary[2] >= -1e-6) {
                    float z = bary[0] * z0 + bary[1] * z1 + bary[2] * z2;
                    float depth = 1f / (z + 1e-6f);
                    if (x < 0 || x >= img.getWidth() || y < 0 || y >= img.getHeight()) continue;
                    if (depth > zBuffer[x][y]) {
                        float intensity = bary[0] * i0 + bary[1] * i1 + bary[2] * i2;
                        int v = (int) (Math.max(0, Math.min(1, intensity)) * 255);
                        int color = (v << 16) | (v << 8) | v;
                        img.setRGB(x, y, color);
                        zBuffer[x][y] = depth;
                    }
                }
            }
        }
    }

    public static void drawTexturedTriangle(BufferedImage img,
                                            float x0, float y0, float z0,
                                            float x1, float y1, float z1,
                                            float x2, float y2, float z2,
                                            float[] tex0, float[] tex1, float[] tex2,
                                            float intensityFace) {
        if (texture == null || tex0 == null || tex1 == null || tex2 == null) return;

        int xmin = (int)Math.max(0, Math.floor(Math.min(x0, Math.min(x1, x2))));
        int xmax = (int)Math.min(img.getWidth() - 1, Math.ceil(Math.max(x0, Math.max(x1, x2))));
        int ymin = (int)Math.max(0, Math.floor(Math.min(y0, Math.min(y1, y2))));
        int ymax = (int)Math.min(img.getHeight() - 1, Math.ceil(Math.max(y0, Math.max(y1, y2))));

        int texW = texture.getWidth();
        int texH = texture.getHeight();

        for (int y = ymin; y <= ymax; y++) {
            for (int x = xmin; x <= xmax; x++) {
                float[] bary = barycentricCoords(x + 0.5f, y + 0.5f, x0, y0, x1, y1, x2, y2);
                if (bary[0] >= -1e-6 && bary[1] >= -1e-6 && bary[2] >= -1e-6) {
                    float z = bary[0] * z0 + bary[1] * z1 + bary[2] * z2;
                    float depth = 1f / (z + 1e-6f);
                    if (x < 0 || x >= img.getWidth() || y < 0 || y >= img.getHeight()) continue;
                    if (depth > zBuffer[x][y]) {
                        double texU = bary[0] * tex0[0] + bary[1] * tex1[0] + bary[2] * tex2[0];
                        double texV = bary[0] * tex0[1] + bary[1] * tex1[1] + bary[2] * tex2[1];
                        texV = 1.0 - texV;

                        int texX = (int) Math.floor(texU * (texW - 1));
                        int texY = (int) Math.floor(texV * (texH - 1));
                        texX = Math.max(0, Math.min(texW - 1, texX));
                        texY = Math.max(0, Math.min(texH - 1, texY));

                        int tcol = texture.getRGB(texX, texY);
                        float intensity = Math.max(0f, Math.min(1f, intensityFace));
                        int r = (int) (((tcol >> 16) & 0xFF) * intensity);
                        int g = (int) (((tcol >> 8) & 0xFF) * intensity);
                        int b = (int) ((tcol & 0xFF) * intensity);
                        int finalColor = (r << 16) | (g << 8) | b;

                        img.setRGB(x, y, finalColor);
                        zBuffer[x][y] = depth;
                    }
                }
            }
        }
    }

    public static float[] projectiveTransform(float[] vertex, float aX, float aY, float u0, float v0) {
        double x = vertex[0], y = vertex[1], z = vertex[2];
        if (z < 1e-6) z = 1e-6;
        double u = (aX * x) / z + u0;
        double v = (aY * y) / z + v0;
        return new float[]{(float) u, (float) v};
    }

    // Барицентрические координаты
    public static float[] barycentricCoords(float x, float y, float x0, float y0, float x1, float y1, float x2, float y2) {
        double dx = x, dy = y;
        double xA = x0, yA = y0, xB = x1, yB = y1, xC = x2, yC = y2;
        double denom = (xA - xC) * (yB - yC) - (xB - xC) * (yA - yC);
        if (Math.abs(denom) < 1e-12) return new float[]{-1f, -1f, -1f};
        double l0 = ((dx - xC) * (yB - yC) - (xB - xC) * (dy - yC)) / denom;
        double l1 = ((xA - xC) * (dy - yC) - (dx - xC) * (yA - yC)) / denom;
        double l2 = 1.0 - l0 - l1;
        return new float[]{(float) l0, (float) l1, (float) l2};
    }

    public static float[] calculateNormal(float[] v0, float[] v1, float[] v2) {
        float[] u = {v1[0] - v0[0], v1[1] - v0[1], v1[2] - v0[2]};
        float[] v = {v2[0] - v0[0], v2[1] - v0[1], v2[2] - v0[2]};
        return new float[]{u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
    }

    public static float dotProduct(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    public static float[] normalize(float[] v) {
        double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (l < 1e-12) return new float[]{0f, 0f, 0f};
        return new float[]{(float) (v[0] / l), (float) (v[1] / l), (float) (v[2] / l)};
    }

    private static float[] safeGet(ArrayList<float[]> arr, int idx) {
        if (arr == null) return null;
        if (idx < 0 || idx >= arr.size()) return null;
        return arr.get(idx);
    }

    private static boolean isValidScreen(float[] s) {
        if (s == null) return false;
        if (Float.isNaN(s[0]) || Float.isNaN(s[1]) || Float.isInfinite(s[0]) || Float.isInfinite(s[1])) return false;
        return true;
    }

    public static void initializeZBuffer() {
        for (int i = 0; i < zBuffer.length; i++) Arrays.fill(zBuffer[i], 0f);
    }

    public static BufferedImage flipImageVertically(BufferedImage original) {
        int w = original.getWidth(), h = original.getHeight();
        BufferedImage flipped = new BufferedImage(w, h, original.getType());
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) flipped.setRGB(x, h - 1 - y, original.getRGB(x, y));
        return flipped;
    }
}