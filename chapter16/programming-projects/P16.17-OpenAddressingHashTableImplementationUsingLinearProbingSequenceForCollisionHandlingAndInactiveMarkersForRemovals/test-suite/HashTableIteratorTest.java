import org.junit.Assert;
import org.junit.Test;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
// import static HashTableTestsUtilities.*; todo: figure out how to import these static methods

public class HashTableIteratorTest
{
    private HashTable hashTable;
    private Iterator iterator;

    @org.junit.Before
    public void setUp()
    {
        hashTable = new HashTable(5);
        // todo: remove following line
        iterator = hashTable.iterator(); // todo: should be initialised after adding items to HT at start of tests else concurrent modification exception... initialise at start of each test
    }

    @Test
    public void hasNextReturnsTrueWhenAtMiddleOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        // initialise iterator here
        iterator.next(); // one | two three
        boolean hasNext = iterator.hasNext();
        Assert.assertTrue("has next at middle of on non empty hash table should return true", hasNext);
    }

    @Test
    public void hasNextReturnsFalseWhenAtStartOfEmptyHashTable()
    {
        // initialise iterator here
        boolean hasNext = iterator.hasNext();
        Assert.assertFalse("hasNext on empty hash table should return false", hasNext);
    }

    @Test
    public void hasNextReturnsTrueWhenAtStartOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        // initiate iterator here
        boolean hasNext = iterator.hasNext();
        Assert.assertTrue("has next at start of non empty hash table should return true", hasNext);
    }

    @Test
    public void hasNextReturnsFalseWhenAtEndOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        // instantiate iterator here
        iterator.next(); // one | two three
        iterator.next(); // one two | three
        iterator.next(); // one two three |
        boolean hasNext = iterator.hasNext(); // expected false
        Assert.assertFalse("has next at end of non empty hash table should return false", hasNext);
    }

    @Test
    public void nextThrowsConcurrentModificationExceptionIfHashTableModifiedOutsideOfIterator()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next();
        hashTable.add("a fourth item");
        Assert.assertThrows(
                "Mutating the hash table outside of the iterator and then mutating the iterator with next() should have thrown a ConcurrentModificationException but didn't.",
                ConcurrentModificationException.class, () ->
                {
                    iterator.next();
                });
    }

    @Test
    public void removeThrowsConcurrentModificationExceptionIfHashTableModifiedOutsideOfIterator()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next(); // one | two three
        hashTable.add("a fourth item");
        Assert.assertThrows(
                "Mutating the hash table outside of the iterator and then mutating the iterator with remove() should have thrown a ConcurrentModificationException but didn't.",
                ConcurrentModificationException.class, () ->
                {
                    iterator.remove();
                });
    }

    @Test
    public void nextReturnsNextItemAtStartOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        String actualNextItem = (String) iterator.next(); // one | two three
        String expected = "one";
        String errorMessage = String.format("next() didn't return expected next item: %s.", expected);
        Assert.assertEquals(errorMessage, expected, actualNextItem);
    }

    @Test
    public void nextReturnsNextItemInMiddleOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next(); // one | two three
        String actualNextItem = (String) iterator.next(); // one two | three
        String expected = "two";
        String errorMessage = String.format("next() didn't return expected next item: %s.", expected);
        Assert.assertEquals(errorMessage, expected, actualNextItem);
    }

    @Test
    public void nextThrowsNoSuchElementExceptionInEmptyHashTable()
    {
        iterator = hashTable.iterator();
        Assert.assertThrows(
                "Calling next() should have thrown NoSuchElementException on an empty hash table.",
                NoSuchElementException.class, () ->
                {
                    iterator.next();
                });
    }

    @Test
    public void nextThrowsNoSuchElementExceptionWhenNoMoreItemsLeftInHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        for(int counter = 0; counter < 3; counter++) { iterator.next(); }
        Assert.assertThrows(
                "Calling next() should have thrown NoSuchElementException at the end of a non-empty hash table.",
                NoSuchElementException.class, () ->
                {
                    iterator.next();
                });
    }

    @Test
    public void removeRemovesLastItemReturnedByNextFromHashTable()
    {
        String item = "first";
        hashTable.add(item);
        iterator = hashTable.iterator();
        iterator.next();
        iterator.remove();
        Assert.assertFalse(String.format("Calling remove() should have removed the item %s form the hashtable", item), hashTable.contains(item));
    }

    @Test
    public void removeThrowsIllegalStateExceptionIfNextMethodHasNotYetBeenCalled()
    {
        String item = "first";
        hashTable.add(item);
        iterator = hashTable.iterator();
        Assert.assertThrows("Calling remove() should have thrown an IllegalStateException when the next method was not called beforehand.", IllegalStateException.class, () -> iterator.remove());
    }

    @Test
    public void removeThrowsIllegalStateExceptionIfCalledImmediatelyAfterCallingRemove()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next();
        iterator.next();
        iterator.remove();
        Assert.assertThrows("Calling remove() immediately after calling remove() should throw an IllegalStateException.", IllegalStateException.class, () -> iterator.remove());
    }
}
