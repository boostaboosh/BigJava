import java.util.*;

public class HashTable extends AbstractSet
{
    private static final double MAX_LOAD_FACTOR = 0.75;
    private static final double MIN_LOAD_FACTOR = 0.25;
    private static final int MIN_ALLOWABLE_CAPACITY = 2;
    private static final int DEFAULT_MIN_CAPACITY = 4;
    private final int minCapacity;
    private Object[] hashTable;
    private int size;
    private int modifiedCounter;

    public HashTable()
    {
        this(DEFAULT_MIN_CAPACITY);
    }

    /**
     * Creates an empty hash table with a backing table with a provided minimum capacity.
     * @param minCapacity the minimum size of the backing table
     */
    public HashTable(int minCapacity)
    {
        if (minCapacity < MIN_ALLOWABLE_CAPACITY) throw new IllegalArgumentException("min capacity must be at least 2");
        this.minCapacity = minCapacity;
        hashTable = new Object[minCapacity];
        size = 0;
        modifiedCounter = 0;
    }

    @Override
    public boolean add(Object item)
    {
        int index = getCompressedHashCode(item);
        int slotForItem = getSlotWithItemOrFirstEmptySlotFromIndex(index, item);
        if (item.equals(hashTable[slotForItem])) return false;
        addItemAtLocation(item, slotForItem);
        resizeIfNeeded();
        return true;
    }

    private int getSlotWithItemOrFirstEmptySlotFromIndex(int index, Object item)
    {
        while (true)
        {
            if (index == hashTable.length) index = 0;
            if (hashTable[index] == null || hashTable[index].equals(item)) return index;
            index++;
        }
    }

    private int getCompressedHashCode(Object item)
    {
        return getCompressedHashCode(item, hashTable.length);
    }

    private int getCompressedHashCode(Object item, int tableLength)
    {
        return Math.floorMod(item.hashCode(), tableLength);
    }

    private void resizeIfNeeded()
    {
        double loadFactor = getLoadFactor();
        if (loadFactor > MAX_LOAD_FACTOR)
        {
            doubleTableLength();
        } else if (loadFactor < MIN_LOAD_FACTOR)
        {
            halfTableLength();
        }
    }

    @Override
    public boolean contains(Object o)
    {
        int itemPos = getSlotWithItemOrFirstEmptySlotFromIndex(getCompressedHashCode(o), o);
        return hashTable[itemPos] != null;
    }

    @Override
    public boolean remove(Object item)
    {
        int itemPos = getSlotWithItemOrFirstEmptySlotFromIndex(getCompressedHashCode(item), item);
        if (hashTable[itemPos] == null) return false;
        removeItemAtLocation(itemPos);
        resizeIfNeeded();
        return true;
    }

    private void halfTableLength()
    {
        int newLength = hashTable.length / 2;
        if (newLength < minCapacity) return;
        hashTable = resizeTable(newLength);
    }

    private Object[] resizeTable(int newLength)
    {
        Object[] newHashTable = new Object[newLength];
        for (Object object : hashTable) {
            if (object != null)
            {
                int newCompressedHash = getCompressedHashCode(object, newLength);
                placeInNextEmptySpot(object, newHashTable, newCompressedHash);
            }
        }
        return newHashTable;
    }

    private void addItemAtLocation(Object item, int location)
    {
        hashTable[location] = item;
        size++;
        modifiedCounter++;
    }

    private void removeItemAtLocation(int location)
    {
        hashTable[location] = null;
        int nextPos = location + 1;
        int lastPos = hashTable.length - 1;
        if (nextPos > lastPos) nextPos = 0;
        repositionFromLocationToNextEmptyPosition(nextPos);
        modifiedCounter++;
        size--;
    }

    private void repositionFromLocationToNextEmptyPosition(int location)
    {
        while(hashTable[location] != null)
        {
            Object itemToRepos = hashTable[location];
            int newPos = getCompressedHashCode(itemToRepos);
            hashTable[location] = null;
            placeInNextEmptySpot(itemToRepos, hashTable, newPos);
            location++;
            if (location == hashTable.length) location = 0;
        }
    }

    private static void placeInNextEmptySpot(Object item, Object[] table, int pos)
    {
        do {
            if (pos == table.length) pos = 0;
            if (table[pos] == null)
            {
                table[pos] = item;
                return;
            }
            pos++;
        } while (true);
    }

    private double getLoadFactor()
    {
        if (size == 0) return 0;
        return (double) size / hashTable.length;
    }

    private void doubleTableLength()
    {
        int newLength = hashTable.length * 2;
        if (newLength < hashTable.length) throw new IllegalStateException("Too many items in hash table");
        hashTable = resizeTable(newLength);
    }

    @Override
    public Iterator iterator() {
        return new HashTableIterator();
    }

    private class HashTableIterator implements Iterator
    {
        private final Object[] hashTableCopy;
        private int previousItemPos;
        private boolean isAfterNext;
        private int modifiedCounter;

        public HashTableIterator()
        {
            hashTableCopy = Arrays.copyOf(HashTable.this.hashTable, HashTable.this.hashTable.length);
            previousItemPos = -1;
            isAfterNext = false;
            modifiedCounter = HashTable.this.modifiedCounter;
        }

        public boolean hasNext()
        {
            if (previousItemPos == - 1 && size != 0) return true;
            return getNextNonEmptyPosAfter(previousItemPos) != -1;
        }

        private int getNextNonEmptyPosAfter(int pos)
        {
            for (int i = pos + 1; i < hashTableCopy.length; i++)
            {
                if (hashTableCopy[i] != null) return i;
            }
            return -1;
        }

        public Object next()
        {
            throwExceptionIfTableModifiedOutsideOfThisIterator();
            int nextNonEmptyPos = getNextNonEmptyPosAfter(previousItemPos);
            if (nextNonEmptyPos == -1) throw new NoSuchElementException("no next element in table");
            previousItemPos = nextNonEmptyPos;
            isAfterNext = true;
            return hashTableCopy[nextNonEmptyPos];
        }

        private void throwExceptionIfTableModifiedOutsideOfThisIterator()
        {
            if (modifiedCounter != HashTable.this.modifiedCounter)
            {
                throw new ConcurrentModificationException("hash table was mutated outside of this iterator");
            }
        }

        public void remove()
        {
            throwExceptionIfTableModifiedOutsideOfThisIterator();
            if (!isAfterNext) throw new IllegalStateException("remove() was not called immediately after a call to the next() method");
            HashTable.this.remove(hashTableCopy[previousItemPos]);
            hashTableCopy[previousItemPos] = null;
            isAfterNext = false;
            modifiedCounter = HashTable.this.modifiedCounter;
        }
    }

    @Override
    public int size() {
        return size;
    }
}
