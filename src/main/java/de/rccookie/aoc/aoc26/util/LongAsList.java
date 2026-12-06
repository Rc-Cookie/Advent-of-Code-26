package de.rccookie.aoc.aoc26.util;

import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

import de.rccookie.util.Console;
import de.rccookie.util.EmptyIteratorException;
import de.rccookie.util.IterableIterator;
import org.jetbrains.annotations.NotNull;

public class LongAsList {

    public final int bits;
    public final long mask;

    public LongAsList(int minCapacity) {
        assert 1 < minCapacity && minCapacity <= 64;
        bits = 64 / minCapacity;
        mask = Long.MAX_VALUE >>> (64 - bits);
    }

    public String toString(long list) {
        if(list == 0)
            return "[]";
        StringBuilder str = new StringBuilder();
        forEach(list, x -> {
            if(str.isEmpty())
                str.append('[');
            else str.append(',').append(' ');
            str.append(x);
        });
        return str.append(']').toString();
    }

    public int size(long list) {
        int s = 0;
        while(list != 0) {
            list >>>= bits;
            s++;
        }
        return s;
    }

    public int get(long list, int i) {
        int val = (int) ((list >>> i * bits) & mask);
        if(val == 0)
            throw new IndexOutOfBoundsException("Index " + i + " for size " + size(list));
        return val;
    }

    public Iterator it(long list) {
        return new Iterator(list, bits, mask);
    }

    public IntStream stream(long list) {
        int[] arr = new int[size(list)];
        toArray(list, arr);
        return IntStream.of(arr);
    }

    public boolean contains(long list, int val) {
        while(list != 0) {
            if((list & mask) == val)
                return true;
            list >>>= bits;
        }
        return false;
    }

    public int indexOf(long list, int val) {
        int i = 0;
        while(list != 0) {
            if((list & mask) == val)
                return i;
            i++;
            list >>>= bits;
        }
        return -1;
    }

    public void forEach(long list, IntConsumer action) {
        while(list != 0) {
            action.accept((int) (list & mask));
            list >>>= bits;
        }
    }

    public int toArray(long list, int[] dst) {
        int i = 0;
        while(list != 0) {
            dst[i] = (int) (list & mask);
            ++i;
            list >>>= bits;
        }
        return i;
    }

    public int toArray(long list, short[] dst) {
        int i = 0;
        while(list != 0) {
            dst[i] = (short) (list & mask);
            ++i;
            list >>>= bits;
        }
        return i;
    }

    public int toArray(long list, byte[] dst) {
        int i = 0;
        while(list != 0) {
            dst[i] = (byte) (list & mask);
            ++i;
            list >>>= bits;
        }
        return i;
    }

    public void add(long[] array, int i, int val) {
        add0(array, i, val, false);
    }

    public boolean addUnique(long[] array, int i, int val) {
        return add0(array, i, val, true);
    }

    private boolean add0(long[] array, int i, int val, boolean unique) {
        assert val == (val & mask);
        long v = val & mask;
        long m = mask;
        long list = array[i];
        while(v != 0) {
            long item = list & m;
            if(item == 0) {
                array[i] = list | v;
                return true;
            }
            if(unique && item == v)
                return false;
            v <<= bits;
            m <<= bits;
        }
        if(m != 0)
            throw new IllegalArgumentException("Trying to add 0 to long-list");
        throw new IllegalStateException("No more capacity to add " + val);
    }

    public int dequeue(long[] array, int i) {
        long list = array[i];
        if(list == 0)
            throw new NoSuchElementException("Empty list");
        int val = (int) (list & mask);
        array[i] = list >>> bits;
        return val;
    }

    public int pop(long[] array, int i) {
        long list = array[i];
        if(list == 0)
            throw new NoSuchElementException("Empty list");
        int s = (size(list) - 1) * bits;
        int val = (int) (list >>> s);
        array[i] &= ~(mask << s);
        return val;
    }


    public static final class Iterator implements PrimitiveIterator.OfInt, IterableIterator<Integer> {

        private long list;
        private final long bits;
        private final long mask;

        public Iterator(long list, long bits, long mask) {
            this.list = list;
            this.bits = bits;
            this.mask = mask;
        }

        @Override
        public boolean hasNext() {
            return list != 0;
        }

        @Override
        public int nextInt() {
            int val = (int) (list & mask);
            if(val == 0)
                throw new EmptyIteratorException();
            list >>>= bits;
            return val;
        }

        @Override
        @NotNull
        public Iterator iterator() {
            return this;
        }
    }


    static void main() {
        long[] data = { 0 };
        LongAsList l = new LongAsList(4);
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
        l.addUnique(data, 0, 1);
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
        l.addUnique(data, 0, 2);
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
        l.addUnique(data, 0, 3);
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
        l.addUnique(data, 0, 2);
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
        l.addUnique(data, 0, 4);
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
        Console.log(l.pop(data, 0));
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
        Console.log(l.dequeue(data, 0));
        Console.log(l.toString(data[0]), l.stream(data[0]).boxed().toList(), l.size(data[0]));
    }
}
