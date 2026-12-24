package com.example.rgr_kitpo.persist;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * JSON-сериализация/десериализация структуры данных.
 *
 * <p>Формат файла (pretty-printed JSON):</p>
 * <pre>
 * {
 *   "typeName": "IntegerBitSet",
 *   "elements": [
 *     "{1, 5, 10}",
 *     "{3, 7}",
 *     "{2}"
 *   ]
 * }
 * </pre>
 *
 * <p>Поле {@code typeName} определяет, какой прототип из {@link UserFactory}
 * использовать для парсинга строк элементов. Сами элементы хранятся как
 * результат {@code toString()}, что позволяет не привязывать формат к
 * внутреннему устройству конкретного типа.</p>
 *
 * <p>Порт на Android: {@code org.json} встроен в платформу, {@code JSONException} — checked,
 * поэтому оборачивается в {@link IOException}; {@code Files.readString} заменён на чтение потока.</p>
 */
public class JsonSerializer implements Serializer {

    private static final String KEY_TYPE     = "typeName";
    private static final String KEY_ELEMENTS = "elements";

    @Override
    public void save(UserType typePrototype, SinglyLinkedList list, OutputStream out) throws IOException {
        try {
            JSONObject root = new JSONObject();
            root.put(KEY_TYPE, typePrototype.typeName());

            JSONArray arr = new JSONArray();
            list.forEach(obj -> arr.put(obj.toString()));
            root.put(KEY_ELEMENTS, arr);

            out.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (JSONException e) {
            throw new IOException("Ошибка формирования JSON: " + e.getMessage(), e);
        }
    }

    @Override
    public String peekTypeName(InputStream in) throws IOException {
        String content = readAll(in);
        try {
            JSONObject root = new JSONObject(content);
            return root.optString(KEY_TYPE, null);
        } catch (JSONException e) {
            throw new IOException("Некорректный JSON: " + e.getMessage(), e);
        }
    }

    @Override
    public SinglyLinkedList load(UserFactory factory, InputStream in) throws IOException {
        String content = readAll(in);
        try {
            JSONObject root = new JSONObject(content);

            String typeName = root.getString(KEY_TYPE);
            UserType proto = factory.getBuilderByName(typeName);
            if (proto == null) {
                throw new IOException("Неизвестный тип: \"" + typeName + "\"");
            }

            JSONArray arr = root.getJSONArray(KEY_ELEMENTS);
            SinglyLinkedList list = new SinglyLinkedList();
            for (int i = 0; i < arr.length(); i++) {
                list.addToEnd(proto.parseValue(arr.getString(i)));
            }
            return list;
        } catch (JSONException e) {
            throw new IOException("Некорректный JSON: " + e.getMessage(), e);
        }
    }

    /** Читает поток целиком в строку (UTF-8): {@code InputStream.readAllBytes()} недоступен на minSdk 24. */
    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        while ((n = in.read(chunk)) != -1) {
            buffer.write(chunk, 0, n);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }
}