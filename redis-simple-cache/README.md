# Redis Simple Cache

## Goal

Create a simple Java console application that uses **Redis** as a **cache** in front of a slow database.

Students should practice:

```text
caching ideas: hit, miss, expiry (TTL), invalidation, stale data
installing and starting a Redis server
connecting from Java (Jedis)
commands: SET / SETEX, GET, DEL, TTL, INCR, EXPIRE
the cache-aside pattern
caching "not found" answers
counters and a simple rate limiter
Maven dependencies
```

## What Is A Cache? (short)

A **cache** is a **fast copy** of data that is slow to get. The database stays the **source of truth**; the cache may be deleted at any moment and nothing is lost.

| Word | Meaning |
|---|---|
| **hit** | the data was in the cache |
| **miss** | it was not, so we ask the database |
| **TTL** (time to live) | after this time the entry is deleted by itself |
| **invalidation** | removing an entry because the real data changed |
| **stale** | the cache holds an old value |
| **eviction** | Redis removes entries when its memory is full (setting `maxmemory-policy`) |

Cache data that is **read often** and **changes rarely**. Do not cache what must always be exact (the money on a bank account).

## What Is Redis?

Redis is a **key-value** NoSQL database that keeps data **in memory**, so it answers in less than a millisecond. A key is a text, like `shop:product:1` (the `:` is only a naming habit). The value can be a text, a number, a list, a set, a hash and more. This module uses texts (JSON) and numbers.

## The Patterns

**Cache-aside** (the most common one):

```text
read:   look in the cache ──hit──> return it
             │ miss
             └──> read the database ──> put it in the cache (with a TTL) ──> return it

write:  change the database ──> DELETE the cache entry
```

- **Why delete, and not update the cache?** Deleting is simpler: the next read loads the correct value.
- **Why the database first?** If you delete first, another request can read the old row before you change it, and put the old value back.
- **Why still a TTL?** It is a safety net: even if an invalidation is forgotten or fails, stale data does not live forever.

Other patterns, to know by name: **write-through** (every write goes to the cache and the database together), **write-behind** (write to the cache now, to the database later: fast, but data can be lost).

Common problems:

| Problem | What happens | A solution |
|---|---|---|
| **cache penetration** | requests for things that do not exist always reach the database | remember "not found" for a short time (Part 2) |
| **cache stampede** | a popular key expires and many requests hit the database at once | let one request reload it (a lock) |
| **cache avalanche** | many keys expire at the same moment | add a small random time to the TTL |

## Install Redis

You need a Redis **server** on your own computer. Do this once.

### macOS

Use [Homebrew](https://brew.sh):

```bash
brew install redis
brew services start redis
```

To stop it later: `brew services stop redis`.

### Windows

Redis runs on Windows inside **WSL** (Linux inside Windows).

1. Open PowerShell as Administrator, run `wsl --install`, then restart the computer.
2. Open **Ubuntu** from the Start menu and create a user.
3. In Ubuntu, follow the Linux steps below.

Your Java program on Windows reaches it at `localhost:6379`.

### Linux (Ubuntu / Debian)

```bash
sudo apt-get update
sudo apt-get install redis-server
sudo service redis-server start
```

For other systems: https://redis.io/docs/latest/operate/oss_and_stack/install/

### Check that it works

```bash
redis-cli ping
```

The answer must be `PONG`.

## Connect From Java

The address is in `src/main/resources/redis.properties`:

```properties
redis.uri=redis://localhost:6379
```

`6379` is the default port. A default local Redis has no password.

## Project

```text
src/main/java/com/example/redis/
├── Main.java                          runs everything, step by step
├── entity/Product.java                the data
├── database/SlowProductDatabase.java  a pretend slow database   (already written)
├── mapper/ProductMapper.java          Product <-> JSON          (already written)
├── util/RedisUtil.java                the connection            (already written)
├── cache/ProductCache.java            YOUR TASK, part 1
├── service/ProductService.java        YOUR TASK, part 2
└── service/Counters.java              YOUR TASK, part 3
```

## Student Tasks

**Part 1 - the cache** (`ProductCache`): `put`, `get`, `putMissing`, `evict`, `secondsToLive`

**Part 2 - cache-aside** (`ProductService`): `findById`, `save`, `deleteById`

**Part 3 - counters** (`Counters`): `recordView`, `getViews`, `allowRequest`

Every method has a comment with the rules.

### The Same Operations In The Shell

Try them in `redis-cli` first:

| What | Command |
|---|---|
| save for 60 seconds | `SETEX shop:product:1 60 '{"id":1,"name":"Keyboard"}'` |
| read | `GET shop:product:1` |
| time left | `TTL shop:product:1` |
| delete | `DEL shop:product:1` |
| count | `INCR shop:views:1` |
| expire a key | `EXPIRE shop:rate:anna 10` |
| list keys (only on your own computer) | `KEYS shop:*` |

To watch what your Java program sends, run `redis-cli monitor` in a second terminal.

## Rules

Use only:

```text
Java
Redis (the Jedis client)
Gson (already used by ProductMapper)
Maven
```

Do not use:

```text
Spring / Spring Cache
a HashMap as your cache
FLUSHALL or FLUSHDB (they delete everything, also other programs' data)
```

## Run From IntelliJ IDEA

Create an `Application` configuration:

- Name: `Redis Simple Cache`
- Main class: `com.example.redis.Main`
- Module classpath: `redis-simple-cache`
- Working directory:

```text
/Users/tigranho/Projects/test/persistence_tasks/redis-simple-cache
```

Or from a terminal, in this folder:

```bash
mvn -q compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.example.redis.Main
```

## Check Your Work

```bash
mvn test
```

- `ProductMapperTest` needs no server.
- The other tests use the real Redis, with their **own keys**, and delete them. If Redis is **not running**, they are **skipped**.

## Expected Practice Flow

1. Install and start Redis. Check with `redis-cli ping`.
2. Run `Main`. Every read takes about 500 ms: there is no cache yet.
3. Implement Part 1 and run `ProductCacheTest`.
4. Implement Part 2. Run `Main` again: the second read is much faster.
5. Implement Part 3.
6. Run `mvn test`. All the tests must pass.

## Think About It

1. What does your application do if Redis is down? What should a cache do then?
2. Which TTL would you choose for a product price? For a list of countries?
3. `allowRequest` runs `INCR` and then `EXPIRE`. What happens if the program stops between them? (Look up `MULTI` or Lua scripts.)
4. Is `MISSING` safe as a marker if the cached values were any text?

## Common Mistakes

| Problem | Reason |
|---|---|
| `Cannot connect to Redis` | The server is not running. Start it (see "Install Redis"). |
| Tests are `Skipped` | Redis is not running. |
| Entries never disappear (`TTL` is `-1`) | You used `set` instead of `setex`. |
| The old price is shown after `save` | The cache entry was not evicted. |
| A new product is "not found" | The `MISSING` marker was not evicted by `save`. |
| `get` returns a broken product or throws | You parsed the `MISSING` marker as JSON. |
| A blocked client is never allowed again | `expire` is called on every request. |
