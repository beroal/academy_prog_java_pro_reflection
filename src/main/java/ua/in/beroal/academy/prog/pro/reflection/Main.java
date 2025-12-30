package ua.in.beroal.academy.prog.pro.reflection;

import java.io.PrintWriter;
import java.lang.reflect.Field;

/**
 * 0. Доработать наш аналог GSON так, чтобы он умел
 * <ol>
 * <li>Работать с полями типа массив</li>
 * <li>Работать с вложенными объектами, например:
 * <pre>{@code
 * class X { }
 * class Y { String name; X x; // !!! }
 * }</pre>
 * </li>
 * </ol>
 *
 * For simplicity, only {@code double} and {@link Double} are supported among atomic types. Other atomic types can be
 * implemented similarly.
 */
public class Main {

    private static void charToJson(char c, PrintWriter r) {
        if (c < 0x20 || c == 0x22 || c == 0x5C) {
            r.printf("\\u%04x", (int) c);
        } else {
            r.append(c);
        }
    }

    private static void stringToJson(String s, PrintWriter r) {
        r.append('"');
        s.chars().forEachOrdered(c -> charToJson((char) c, r));
        r.append('"');
    }

    public static void toJson(Object a, PrintWriter r) throws IllegalAccessException {
        if (a == null) {
            r.append("null");
        } else if (a instanceof String s) {
            stringToJson(s, r);
        } else if (a instanceof Double a1) {
            r.print(a1);
        } else {
            Class<?> class0 = a.getClass();
            if (class0.isArray()) {
                r.append("[");
                Class<?> type = class0.getComponentType();
                if (type == double.class) {
                    var a1 = (double[]) a;
                    boolean isFirst = true;
                    for (var el : a1) {
                        if (isFirst) {
                            isFirst = false;
                        } else {
                            r.append(", ");
                        }
                        r.print(el);
                    }
                } else {
                    var a1 = (Object[]) a;
                    boolean isFirst = true;
                    for (var el : a1) {
                        if (isFirst) {
                            isFirst = false;
                        } else {
                            r.append(", ");
                        }
                        toJson(el, r);
                    }
                }
                r.append("]");
            } else {
                r.append("{");
                boolean isFirst = true;
                for (Field field : class0.getDeclaredFields()) {
                    if (isFirst) {
                        isFirst = false;
                    } else {
                        r.append(", ");
                    }

                    stringToJson(field.getName(), r);
                    r.append(": ");
                    field.setAccessible(true);
                    Class<?> type = field.getType();
                    if (type == double.class) {
                        r.print(field.getDouble(a));
                    } else {
                        toJson(field.get(a), r);
                    }
                }
                r.append("}");
            }
        }
    }

    public static void main(String[] args) throws IllegalAccessException, Exception {
        try (PrintWriter w = new PrintWriter(System.out)) {
            toJson(new C(), w);
        }
    }

}
