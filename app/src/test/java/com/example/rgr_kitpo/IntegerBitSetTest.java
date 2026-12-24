package com.example.rgr_kitpo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.rgr_kitpo.type.Comparator;
import com.example.rgr_kitpo.type.impl.IntegerBitSet;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Юнит-тесты типа данных IntegerBitSet (порт ЛР1, вариант ТД 10). */
public class IntegerBitSetTest {

    private final IntegerBitSet proto = new IntegerBitSet();

    @Test
    public void typeNameIsIntegerBitSet() {
        assertEquals("IntegerBitSet", proto.typeName());
    }

    @Test
    public void parseValueAcceptsAllForms() {
        assertEquals("{1, 5, 10}", proto.parseValue("{1, 5, 10}").toString());
        assertEquals("{1, 3, 5}", proto.parseValue("1 3 5").toString());
        assertEquals("{1, 3, 5}", proto.parseValue("1,3,5").toString());
        assertEquals("{1, 3, 5}", proto.parseValue("  { 1 , 3 , 5 }  ").toString());
        assertEquals("{}", proto.parseValue("{}").toString());
        assertEquals("{}", proto.parseValue("   ").toString());
        assertEquals("{}", proto.parseValue(null).toString());
    }

    @Test
    public void emptySetToStringAndCardinality() {
        IntegerBitSet empty = new IntegerBitSet();
        assertEquals("{}", empty.toString());
        assertEquals(0, empty.cardinality());
    }

    @Test
    public void addAndContains() {
        IntegerBitSet set = new IntegerBitSet();
        set.add(5);
        set.add(0);
        set.add(10);
        assertTrue(set.contains(5));
        assertTrue(set.contains(0));
        assertFalse(set.contains(7));
        assertEquals("{0, 5, 10}", set.toString());
    }

    @Test
    public void negativeValuesAreRejected() {
        IntegerBitSet set = new IntegerBitSet();
        assertThrows(IllegalArgumentException.class, () -> set.add(-1));
        assertThrows(IllegalArgumentException.class, () -> set.contains(-1));
    }

    @Test
    public void setOperationsRunOnClonesAndDoNotChangeArguments() {
        IntegerBitSet a = (IntegerBitSet) proto.parseValue("{1, 5, 10}");
        IntegerBitSet b = (IntegerBitSet) proto.parseValue("{5, 10, 20}");

        IntegerBitSet union = (IntegerBitSet) a.clone();
        union.union(b);
        assertEquals("{1, 5, 10, 20}", union.toString());

        IntegerBitSet intersection = (IntegerBitSet) a.clone();
        intersection.intersection(b);
        assertEquals("{5, 10}", intersection.toString());

        IntegerBitSet difference = (IntegerBitSet) a.clone();
        difference.difference(b);
        assertEquals("{1}", difference.toString());

        assertEquals("{1, 5, 10}", a.toString());
        assertEquals("{5, 10, 20}", b.toString());
    }

    @Test
    public void cardinalityAndComparator() {
        IntegerBitSet small = (IntegerBitSet) proto.parseValue("{1}");
        IntegerBitSet big = (IntegerBitSet) proto.parseValue("{1, 2, 3}");
        assertEquals(1, small.cardinality());
        assertEquals(3, big.cardinality());

        Comparator comparator = proto.getTypeComparator();
        assertTrue(comparator.compare(small, big) < 0);
        assertTrue(comparator.compare(big, small) > 0);
        assertEquals(0, comparator.compare(big, big.clone()));
    }

    @Test
    public void cloneIsIndependentAndCreateIsEmpty() {
        IntegerBitSet source = (IntegerBitSet) proto.parseValue("{1, 2}");
        IntegerBitSet copy = (IntegerBitSet) source.clone();
        copy.add(99);
        assertTrue(copy.contains(99));
        assertFalse(source.contains(99));

        assertEquals(0, ((IntegerBitSet) proto.create()).cardinality());
    }

    @Test
    public void equalsAndHashCode() {
        IntegerBitSet a = (IntegerBitSet) proto.parseValue("{1, 2}");
        IntegerBitSet b = (IntegerBitSet) proto.parseValue("{2, 1}");
        IntegerBitSet c = (IntegerBitSet) proto.parseValue("{1}");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    public void readValueReadsOneLinePerCall() throws Exception {
        String data = "{2, 4}\n{6}\n";
        InputStreamReader in = new InputStreamReader(
                new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
        assertEquals("{2, 4}", proto.readValue(in).toString());
        assertEquals("{6}", proto.readValue(in).toString());
    }
}