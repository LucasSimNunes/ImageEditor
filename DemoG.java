import pt.iscte.greyditor.Editor;
import pt.iscte.greyditor.Greyditor;
import pt.iscte.greyditor.Selection;
import java.util.Random;
import java.util.Scanner;

public class DemoG {

    static int[][] clipboard = null;
    static boolean keepClipboard = true;
    static Random random = new Random();

    static Scanner scanner = new Scanner(System.in);
    static int[][][] history = new int[50][][];
    static int historyCount = 0;

    public static void main(String[] args) {
        Greyditor configuration = new Greyditor("DemoG");

        configuration.addFilter("invert", DemoG::invert);
        configuration.addFilter("darken", DemoG::darken, 0, 255);
        configuration.addFilter("lighten", DemoG::lighten, 0, 255);
        configuration.addFilter("contrast", DemoG::contrast, 0, 100);
        configuration.addEffect("mirror_h", DemoG::espelharhorizontalmente);
        configuration.addEffect("mirror_v", DemoG::espelharverticalmente);
        configuration.addFilter("grao", DemoG::grao, 0, 100);
        configuration.addEffect("margin", DemoG::margem);
        configuration.addEffect("vignete", DemoG::vignette, 0, 150);

        configuration.addOperation("expand", DemoG::expandir);
        configuration.addOperation("posterize", DemoG::posterizar);
        configuration.addOperation("rotate 90º", DemoG::rodar);
        configuration.addOperation("blur", DemoG::blur);
        configuration.addOperation("old_fashion", DemoG::antigo);
        configuration.addOperation("retro", DemoG::retro);

        configuration.addOperation("copy", DemoG::copiar);
        configuration.addOperation("cut", DemoG::cut);
        configuration.addOperation("paste", DemoG::colar);
        configuration.addOperation("undo", DemoG::undo);

        configuration.open("monalisa.jpg");
    }

    static int invert(int tone) {
        return 255 - tone;
    }

    static int darken(int tone, int intensity) {
        return Math.max(0, tone - intensity);
    }

    static int lighten(int tone, int intensity) {
        return Math.min(255, tone + intensity);
    }

    static int contrast(int tone, int intensity) {
        int mid = 128;
        if (mid <= tone) {
            return darken(tone, intensity);
        } else {
            return lighten(tone, intensity);
        }
    }

    static int grao(int tone, int intensity) {
        int noise = random.nextInt(intensity * 2 + 1) - intensity;
        int newTone = tone + noise;
        if (newTone < 0) newTone = 0;
        if (newTone > 255) newTone = 255;
        return newTone;
    }


    static void espelharhorizontalmente(int[][] image) {
        int height = image.length;
        if (height == 0) return;
        int width = image[0].length;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width / 2; x++) {
                int opostx = width - 1 - x;
                int temp = image[y][x];
                image[y][x] = image[y][opostx];
                image[y][opostx] = temp;
            }
        }
    }

    static void espelharverticalmente(int[][] image) {
        int height = image.length;
        if (height == 0) return;
        int width = image[0].length;

        for (int y = 0; y < height / 2; y++) {
            int oposty = height - 1 - y;
            for (int x = 0; x < width; x++) {
                int temp = image[y][x];
                image[y][x] = image[oposty][x];
                image[oposty][x] = temp;
            }
        }
    }

    static void margem(int[][] image) {
        int height = image.length;
        if (height == 0) return;
        int width = image[0].length;
        int margin = 9;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean isTop = y < margin;
                boolean isBottom = y >= height - margin;
                boolean isLeft = x < margin;
                boolean isRight = x >= width - margin;
                if (isTop || isBottom || isLeft || isRight) {
                    image[y][x] = 255;
                }
            }
        }
    }

    static void vignette(int[][] image, int intensity) {
        int height = image.length;
        if (height == 0) return;
        int width = image[0].length;

        int centerX = width / 2;
        int centerY = height / 2;
        double maxDistance = Math.sqrt(Math.pow(centerX, 2) + Math.pow(centerY, 2));

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double distance = Math.sqrt(Math.pow(x - centerX, 2) + Math.pow(y - centerY, 2));
                int amountToDarken = (int) ((distance / maxDistance) * intensity);
                image[y][x] = darken(image[y][x], amountToDarken);
            }
        }
    }

    static int[][] cortar(int[][] image, Editor editor) {
        Selection selection = editor.getSelection();
        if (selection == null) return image;

        int x = selection.x();
        int y = selection.y();
        int w = selection.width();
        int h = selection.height();

        if (w <= 0 || h <= 0) return image;

        int[][] novaImagem = new int[h][w];
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                if (y + i < image.length && x + j < image[0].length) {
                    novaImagem[i][j] = image[y + i][x + j];
                }
            }
        }
        return novaImagem;
    }

    static int[][] expandir(int[][] image, Editor editor) {
        System.out.println("--- EXPANDIR ---");
        System.out.print("Nova Largura (atual " + image[0].length + "): ");
        int newWidth = scanner.nextInt();

        System.out.print("Nova Altura (atual " + image.length + "): ");
        int newHeight = scanner.nextInt();

        if (newWidth <= 0 || newHeight <= 0) {
            return image;
        }
        int[][] novaImagem = new int[newHeight][newWidth];
        int copyH = Math.min(image.length, newHeight);
        int copyW = Math.min(image[0].length, newWidth);

        for (int y = 0; y < copyH; y++) {
            for (int x = 0; x < copyW; x++) {
                novaImagem[y][x] = image[y][x];
            }
        }
        return novaImagem;
    }

    static int[][] posterizar(int[][] image, Editor editor) {
        System.out.println("--- POSTERIZAR ---");
        System.out.print("Número de níveis (2 a 255): ");
        int levels = scanner.nextInt();

        if (levels < 2) levels = 2;
        if (levels > 255) levels = 255;

        int h = image.length;
        int w = image[0].length;
        int[][] newImage = new int[h][w];
        double step = 255.0 / (levels - 1);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int oldTone = image[y][x];
                int newTone = (int) (Math.round(oldTone / step) * step);
                if (newTone > 255) newTone = 255;
                if (newTone < 0) newTone = 0;

                newImage[y][x] = newTone;
            }
        }
        return newImage;
    }

    static int[][] rodar(int[][] image, Editor editor) {
        int h = image.length;
        int w = image[0].length;
        int[][] novaImagem = new int[w][h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                novaImagem[x][h - 1 - y] = image[y][x];
            }
        }
        return novaImagem;
    }

    static int[][] blur(int[][] image, Editor editor) {
        System.out.println("--- BLUR ---");
        System.out.print("Raio do desfoque (ex: 1, 2, 5): ");
        int r = scanner.nextInt();

        if (r < 0) return image;
        return applyBlur(image, r);
    }

    static int[][] antigo(int[][] image, Editor editor) {
        int[][] workCopy = duplicate(image);

        int grainIntensity = 20;
        for (int y = 0; y < workCopy.length; y++) {
            for (int x = 0; x < workCopy[0].length; x++) {
                workCopy[y][x] = grao(workCopy[y][x], grainIntensity);
            }
        }
        vignette(workCopy, 120);
        margem(workCopy);
        return workCopy;
    }

    static int[][] applyBlur(int[][] image, int r) {
        int h = image.length;
        int w = image[0].length;
        int[][] newImage = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int sum = 0;
                int count = 0;
                for (int dy = y - r; dy <= y + r; dy++) {
                    for (int dx = x - r; dx <= x + r; dx++) {
                        if (dy >= 0 && dy < h && dx >= 0 && dx < w) {
                            sum += image[dy][dx];
                            count++;
                        }
                    }
                }
                newImage[y][x] = sum / count;
            }
        }
        return newImage;
    }

    static int[][] retro(int[][] image, Editor editor) {
        int[][] result = applyBlur(image, 2);
        int contrastIntensity = 50;
        for (int y = 0; y < result.length; y++) {
            for (int x = 0; x < result[0].length; x++) {
                result[y][x] = contrast(result[y][x], contrastIntensity);
            }
        }
        vignette(result, 100);
        return result;
    }

    static void saveHistory(int[][] image) {
        if (historyCount < history.length) {
            history[historyCount] = duplicate(image);
            historyCount++;
        } else {
            for(int i=1; i<history.length; i++) {
                history[i-1] = history[i];
            }
            history[history.length-1] = duplicate(image);
        }
    }

    static int[][] duplicate(int[][] image) {
        int h = image.length;
        int w = image[0].length;
        int[][] copy = new int[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                copy[y][x] = image[y][x];
            }
        }
        return copy;
    }

    static int[][] copiar(int[][] image, Editor editor) {
        Selection selection = editor.getSelection();
        if (selection == null) return null;

        int x = selection.x();
        int y = selection.y();
        int w = selection.width();
        int h = selection.height();

        if (w <= 0 || h <= 0) return null;
        clipboard = new int[h][w];
        keepClipboard = true;
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                if (y + i < image.length && x + j < image[0].length) {
                    clipboard[i][j] = image[y + i][x + j];
                }
            }
        }
        return null;
    }

    static int[][] cut(int[][] image, Editor editor) {
        copiar(image, editor);
        keepClipboard = false;

        Selection selection = editor.getSelection();
        if (selection == null) return image;

        int w = selection.width();
        int h = selection.height();
        if (w <= 0 || h <= 0) return image;
        saveHistory(image);


        int x = selection.x();
        int y = selection.y();
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                if (y + i < image.length && x + j < image[0].length) {
                    image[y + i][x + j] = 255;
                }
            }
        }
        return image;
    }

    static int[][] colar(int[][] image, Editor editor) {
        if (clipboard == null) {
            return image;
        }
        saveHistory(image);

        Selection selection = editor.getSelection();
        int startX = 0;
        int startY = 0;
        if (selection != null) {
            startX = selection.x();
            startY = selection.y();
        }
        int clipH = clipboard.length;
        int clipW = clipboard[0].length;

        for (int y = 0; y < clipH; y++) {
            for (int x = 0; x < clipW; x++) {
                int destY = startY + y;
                int destX = startX + x;
                if (destY < image.length && destX < image[0].length) {
                    image[destY][destX] = clipboard[y][x];
                }
            }
        }
        if (!keepClipboard) {
            clipboard = null;
        }

        return image;
    }

    static int[][] undo(int[][] image, Editor editor) {
        if (historyCount > 0) {
            historyCount--;
            return history[historyCount];
        }
        return image;
    }
}