package com.example.rgr_kitpo.persist;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Абстракция сериализатора структуры данных.
 * Позволяет подменять формат хранения (текст, XML, JSON и т.д.)
 * без изменений в GUI и демонстрационном main.
 *
 * <p>Порт на Android: вместо {@code java.nio.file.Path} (API 26+) используются потоки
 * {@link InputStream}/{@link OutputStream} — их дают SAF ({@code ContentResolver}) и тесты.
 * Поток закрывает вызывающая сторона, сериализатор только читает/пишет и сбрасывает буфер.</p>
 */
public interface Serializer {

    /**
     * Сохраняет список в поток.
     *
     * @param typePrototype прототип типа — для определения формата записи
     * @param list          сохраняемый список
     * @param out           поток для записи (закрывает вызывающая сторона)
     * @throws IOException при ошибках ввода/вывода
     */
    void save(UserType typePrototype, SinglyLinkedList list, OutputStream out) throws IOException;

    /**
     * Читает только имя типа из потока, не загружая данные.
     * Позволяет определить тип до полной загрузки.
     *
     * @param in поток для чтения (перед {@link #load} открывается заново)
     * @return имя типа или {@code null}, если не удалось определить
     * @throws IOException при ошибках ввода/вывода
     */
    String peekTypeName(InputStream in) throws IOException;

    /**
     * Загружает список из потока.
     *
     * @param factory фабрика типов (для определения прототипа по имени)
     * @param in      поток для чтения (закрывает вызывающая сторона)
     * @return новый список с загруженными элементами
     * @throws IOException при ошибках ввода/вывода
     */
    SinglyLinkedList load(UserFactory factory, InputStream in) throws IOException;
}