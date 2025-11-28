import java.util.Iterator;
import java.util.NoSuchElementException;

public class HashMap<K,V> {

    /** This class implements HashMap ADT using Open Addressing.
     * Supports multiple hashing functions(SSF,PAF) and probing methods(Linear Probing, Double Hashing)
     * Maximum load factor is adjustable.
     */

    // The dictionary:
    private int numberOfEntries;
    private static final int DEFAULT_CAPACITY = 5; // Must be prime
    private static final int MAX_CAPACITY = 500000;

    // The hash table:
    private TableEntry<K, V>[] hashTable;
    private static final int MAX_SIZE = 2 * MAX_CAPACITY;
    private boolean initialized = false;

    //Adjustable factors:
    private final double MAX_LOAD_FACTOR;
    private final boolean isLP;
    private final boolean isSSF;

    private int collisionCount=0;
    private int primeSize;


    public HashMap(double LF,String function,String PM)
    {
        this(DEFAULT_CAPACITY,LF,function,PM); // Call next constructor
    } // end default constructor

    public HashMap(int initialCapacity,double LF,String function,String PM)
    {
        if (initialCapacity>MAX_CAPACITY) throw new IllegalArgumentException("Initial capacity is greater than maximum capacity.");
        numberOfEntries = 0;
        // Set up hash table:
        int tableSize = getNextPrime(initialCapacity);
        if (tableSize>MAX_SIZE) throw new IllegalArgumentException("Hash table is full.");


        // The cast is safe because the new array contains null entries
        @SuppressWarnings("unchecked")
        TableEntry<K, V>[] temp = (TableEntry<K, V>[])new TableEntry[tableSize];
        hashTable = temp;
        initialized = true;

        if(!(LF==0.5||LF==0.8)) throw new IllegalArgumentException("Maximum load factor must be 0.5 or 0.8.");
        if(!(PM.equals("LP")||(PM.equals("DH")))) throw new IllegalArgumentException("Probing method must be LP or DH.");
        if(!(function.equals("SSF")||function.equals("PAF")))throw new IllegalArgumentException("Hashing function must be SSF or PAF.");

        MAX_LOAD_FACTOR = LF ;
        isLP = PM.equals("LP");
        isSSF=function.equals("SSF");

        updatePrimeSize();//Required for double hashing, calls when table size is changed.
    } // end constructor

    private static class TableEntry<K, V>
    {
        private final K key;
        private V value;
        private States state; // Flags whether this entry is in the hash table
        private enum States {CURRENT, REMOVED} // Possible values of state

        private TableEntry(K searchKey, V dataValue)
        {
            key = searchKey;
            value = dataValue;
            state = States.CURRENT;
        } // end constructor

        private K getKey(){return key;}

        private V getValue(){return value;}

        private void setValue(V value){this.value=value;}

        private void setToRemoved(){state=States.REMOVED;}

        private boolean isRemoved() {return state == States.REMOVED;}

        private boolean isIn(){return !isRemoved();}



    }

    public V getValue(K key)
    {
        checkInitialization();
        V result = null;
        int index = getHashIndex(key);
        index = locate(index, key);
        if (index != -1)
            result = hashTable[index].getValue(); // Key found; get value
        // Else key not found; return null
        return result;
    } // end getValue

    public int getHashIndex(K key){
        int result=-1;
        if(isSSF){
            int sum=0;
            String s=(String)key;
            for(int i=0;i<s.length();i++) sum+=s.charAt(i); // Sum of the ASCII values
            result= sum%hashTable.length;
            if (result < 0) result += hashTable.length;
        }
        else{//PAF Using Horner's rule with constant z=33
            long sum=0;
            String s = (String)key;
            int N = hashTable.length;
            for(int i=0; i<s.length(); i++){
                int charCode = Character.toLowerCase(s.charAt(i)) - 'a' + 1;
                sum = (sum * 33 + charCode);
            }
            result=(int)sum%N;
            if (result < 0) result += N;
        }

        return result;
    }
    // Calculate step size for Double Hashing
    private int getSecondHash(K key ){
        int result=-1; //represents the result d(k)
        // Formula: d(k) = q - (k mod q)
        // 'primeSize' represents 'q'
        if(isSSF){
            int sum=0;
            String s=(String)key;
            for(int i=0;i<s.length();i++) sum+=s.charAt(i);
            result=primeSize-sum%primeSize;
        }
        else{
            long sum = 0;
            String s = (String)key;
            for (int i = 0; i < s.length(); i++) {
                int charCode = Character.toLowerCase(s.charAt(i)) - 'a' + 1; // Convert char to 1-26 range
                sum = (sum * 33 + charCode); // Horner's Rule
            }
            // Calculate (k mod q) safely for large numbers
            sum=sum%primeSize;
            result=primeSize - (int) sum;
            if (result < 0) result += hashTable.length;
        }
        return result;
    }

    public void add(K key, V value)
    {
        checkInitialization();

        if ((key == null) || (value == null))
            throw new IllegalArgumentException("Cannot add null to a dictionary.");
        else
        {
            V oldValue;                 // Value to return
            int index = getHashIndex(key);
            index = probe(index, key);  // Check for and resolve collision

            // Assertion: index is within legal range for hashTable
            assert (index >= 0) && (index < hashTable.length);

            if ( (hashTable[index] == null) || hashTable[index].isRemoved() )
            { // Key not found, so insert new entry
                hashTable[index] = new TableEntry<>(key, value);
                numberOfEntries++;
                oldValue = null;
            }
            else
            { // Key found; get old value for return and then replace it
                oldValue = hashTable[index].getValue();
                hashTable[index].setValue(value);
            } // end if

            if (isHashTableTooFull())   enlargeHashTable();

        } // end if
    } // end add

    private void enlargeHashTable()
    {
        TableEntry<K, V>[] oldTable = hashTable;
        int oldSize = hashTable.length;
        int newSize = getNextPrime(oldSize+oldSize);

        // The cast is safe because the new array contains null entries
        @SuppressWarnings("unchecked")
        TableEntry<K, V>[] temp = (TableEntry<K, V>[])new TableEntry[newSize];
        hashTable = temp;
        updatePrimeSize();
        numberOfEntries = 0; // Reset number of dictionary entries, since
                            // it will be incremented by add during rehash

        for (int index = 0; index < oldSize; index++)
        {
            if ((oldTable[index] != null) && oldTable[index].isIn())
                add(oldTable[index].getKey(), oldTable[index].getValue());
        } // end for
    } // end enlargeHashTable

    private int probe(int index, K key)
    {
        boolean found = false;
        int removedStateIndex = -1; // Index of first location in removed state
        int lookUp=0;
        int initialIndex= index;
        int stepSize = 0;
        if (!isLP) stepSize = getSecondHash(key);

        while ( !found && (hashTable[index] != null)&& (lookUp < hashTable.length) )
        {
            if (hashTable[index].isIn())
            {
                if (key.equals(hashTable[index].getKey()))
                    found = true; // Key found
                else
                    // Follow probe sequence
                    if(isLP) {index = (index + 1) % hashTable.length; collisionCount++;} // Linear probing
                    else{
                        lookUp++;
                        collisionCount++;
                        // Formula : h2(k)=(h(k)+j*d(k))mod N
                        long newIndex = (long) initialIndex + (long) lookUp * stepSize;
                        index = (int) (newIndex % hashTable.length);
                        if (index < 0) index += hashTable.length;
                    }
            }
            else // Skip entries that were removed
            {
                // Save index of first location in removed state
                if (removedStateIndex == -1)
                    removedStateIndex = index;

                if(isLP){index = (index + 1) % hashTable.length; collisionCount++;} // Linear probing
                else {
                    lookUp++;
                    collisionCount++;
                    // Formula : h2(k)=(h(k)+j*d(k))mod N
                    long newIndex = (long) initialIndex + (long) lookUp * stepSize;
                    index = (int) (newIndex % hashTable.length);
                    if (index < 0) index += hashTable.length;
                }
            }
        } // end while

        // Assertion: Either key or null is found at hashTable[index]
        if (found || (removedStateIndex == -1) )
            return index;       // Index of either key or null
        else
            return removedStateIndex; // Index of an available location
    }

    // Precondition: checkInitialization has been called.
    private int locate(int index, K key)
    {
        boolean found = false;
        int lookUp=0;
        int initialIndex= index;
        int stepSize=0;

        if (!isLP) stepSize = getSecondHash(key);
        while (!found && (hashTable[index] != null)&&(lookUp < hashTable.length))
        {
            if (hashTable[index].isIn() &&
                    key.equals(hashTable[index].getKey()))
                found = true; // Key found
            else
                // Follow probe sequence
                if(isLP){ index = (index + 1) % hashTable.length;}// Linear probing
                else {
                    lookUp++;
                    long newIndex = (long) initialIndex + (long) lookUp * stepSize;
                    index = (int) (newIndex % hashTable.length);
                    if (index < 0) index += hashTable.length;
                }
        } // end while
        // Assertion: Either key or null is found at hashTable[index]

        int result = -1;
        if (found) result = index;

        return result;
    } // end locate


private void checkInitialization(){if(!initialized) throw new IllegalStateException("Hash Table is not initialized.");}


private boolean isHashTableTooFull() {
    double loadFactor = (double) numberOfEntries / hashTable.length;
    return loadFactor >= MAX_LOAD_FACTOR;
    }


private int getNextPrime(int number){
    if(isPrime(number)) return number;
    if(number<=1) return 2;
    int result=number;
    if(number%2==0) result=number+1;
    while(!isPrime(result)) result+=2;
    return result;
    }

private boolean isPrime(int number){
    if(number<=1) return false;
    if(number==2||number==3) return true;
    if(number%2==0) return false;
    for(int i=3;i<=Math.sqrt((double)number);i+=2) if (number % i == 0) return false;
    return true;
}



     private class KeyIterator implements Iterator<K>
    {
        private int currentIndex; // Current position in hash table
        private int numberLeft; // Number of entries left in iteration

        private KeyIterator()
        {
            currentIndex = 0;
            numberLeft = numberOfEntries;
        } // end default constructor
        public boolean hasNext() {return numberLeft > 0;} // end hasNext

        public K next()
        {
            K result = null;
            if (hasNext()) {
                // Skip table locations that do not contain a current entry
                while ( (hashTable[currentIndex] == null) ||
                        hashTable[currentIndex].isRemoved() )
                {
                    currentIndex++;
                } // end while
                result = hashTable[currentIndex].getKey();
                numberLeft--;
                currentIndex++;
            }
            else throw new NoSuchElementException();

            return result;
        } // end next

        public void remove() {throw new UnsupportedOperationException();} // end remove
    } // end KeyIterator

    public Iterator<K> getKeyIterator() {return new KeyIterator();}


    public int getCollisionCount(){return collisionCount;}

    private void updatePrimeSize() {   //Required in double hashing
        int q = hashTable.length - 1;
        while (!isPrime(q)) q--;
        this.primeSize = q;
    }

}

