# CME2201_HW1_search_engine

A simple **inverted-index search engine** for CNN news articles, built in Java entirely on top of a **custom HashMap ADT** (no `java.util.HashMap`). Written as Homework 1 for CME2201 (Data Structures).

## Overview

The program reads a CSV of ~1000 CNN articles, tokenizes each article's text, and builds an inverted index (`word -> {articleID -> frequency}`) using a hand-rolled hash table with open addressing. At query time it either:

- looks the input up directly as an **article ID**, or
- treats it as free text, scores every matching article by summed word frequency, and returns the **top 5 most relevant articles**.

It also benchmarks indexing and average search time.

## Features

- **Custom `HashMap<K,V>` ADT** implemented with open addressing (no chaining), supporting:
  - Two hash functions: **SSF** (sum of ASCII values) and **PAF** (polynomial accumulation / Horner's rule, base 33)
  - Two collision-resolution strategies: **Linear Probing (LP)** and **Double Hashing (DH)**
  - Configurable max load factor (0.5 or 0.8) with automatic table resizing to the next prime size
  - Lazy deletion, key iterator, and collision counting for benchmarking
- **Inverted index** mapping each token to the articles it appears in and how often
- **Stop-word filtering** (loaded from `stop_words_en.txt`)
- Robust tokenizer that strips punctuation, numbers, and a wide range of Unicode symbols/currency marks
- Ranked free-text search (by cumulative term frequency) and direct article-ID lookup
- Built-in timing: indexing time, average search time, and total hash collisions

## Project Structure

| File | Description |
|---|---|
| `Main.java` | Entry point. Runs a batch of test queries from `search.txt`, prints average search time, then opens an interactive prompt for ID/text queries. |
| `SearchEngine.java` | Loads articles and stop words, builds the inverted index, and implements ID lookup / ranked text search. |
| `HashMap.java` | Generic open-addressing HashMap ADT (SSF/PAF hashing, LP/DH probing, resizing, iteration). |
| `Article.java` | Data model for a single CNN article (ID, author, date, category, headline, text, etc.) with a details-printing helper. |

## Requirements

- Java 8+ (JDK)
- The following files present in the working directory at runtime:
  - `CNN_Articels_1000.csv` — the article dataset
  - `stop_words_en.txt` — one stop word per line
  - `search.txt` — one benchmark query per line (used by `Main` for the average-search-time test)

## Usage

```bash
# Compile
javac *.java

# Run (make sure CNN_Articels_1000.csv, stop_words_en.txt, and search.txt
# are in the same directory as the compiled classes)
java Main
```

On startup the program will:
1. Print the active configuration (hash function, probing method, load factor).
2. Build the index and print indexing time and total collisions.
3. Run the queries in `search.txt` and print the average search time.
4. Drop into an interactive loop — enter an **article ID** to view full details, or free **text** to get the top 5 matching articles, e.g.:

```
> Enter ID or text : climate change policy
Query : climate change policy
Top five relevant articles:
1 - ID: (12345) Score: (18) Some Headline...
2 - ID: (67890) Score: (12) Another Headline...
...
Search time : 2.31 ms.
```

## Configuration

`SearchEngine.java` exposes a few constants at the top of the class for experimenting with the underlying data structure:

```java
private double LOAD_FACTOR = 0.5;   // 0.5 or 0.8
private String HASH_FUNC   = "PAF"; // "SSF" or "PAF"
private String PROBING     = "DH";  // "LP" or "DH"
```

Changing these lets you compare indexing/search performance and collision counts across hashing strategies.

## Notes

This project was built for coursework purposes to demonstrate implementing a hash table ADT from scratch (rather than using built-in Java collections) and applying it to a real information-retrieval task.
