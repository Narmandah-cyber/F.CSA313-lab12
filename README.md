# F.CSA313 Lab 12 — Загварт суурилсан тест ба хязгаартай загвар шалгалт

**Оюутан:** Г. Нармандах  
**Оюутны дугаар:** B232270057

## Орчны мэдээлэл

Java хувилбарын бодит гаралт:

```text
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Homebrew (build 17.0.20.1+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.20.1+0, mixed mode, sharing)
```

Maven хувилбарын бодит гаралт:

```text
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 17.0.20.1, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.20.1/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.6.2", arch: "aarch64", family: "mac"
```

## Лабораторийн зорилго

Энэ лабораторийн зорилго нь GumballMachine-ийн төлөв, үйл явдлын загвараас шилжилтийн тест зохиож, хязгаартай төлөвийн загвар шалгалтаар инвариантуудыг шалгах юм.

## A. GumballMachine-ийн FSM

Доорх төлөвийн диаграммыг `GumballMachine.java` файлын спецификацаас гаргасан. Үйл явдлын шилжилт 13 байна: IDLE төлөвөөс 4, READY төлөвөөс 5, SOLD_OUT төлөвөөс 4. Эхлэх үеийн үлдэгдлээс шалтгаалсан хоёр эхлэлийн шилжилтийг мөн үзүүлэв.

```mermaid
stateDiagram-v2
    [*] --> IDLE: initialize [gumballs > 0] / hasCoin = false
    [*] --> SOLD_OUT: initialize [gumballs == 0] / hasCoin = false

    IDLE --> READY: insertCoin() [always] / accept coin, return true
    IDLE --> IDLE: ejectCoin() [always] / ignore event, return false
    IDLE --> IDLE: turnCrank() [always] / ignore event, return false
    IDLE --> IDLE: refill(n) [n > 0] / add n gumballs, return true

    READY --> READY: insertCoin() [always] / return extra coin, return false
    READY --> IDLE: ejectCoin() [always] / eject coin, return true
    READY --> IDLE: turnCrank() [gumballs > 1] / dispense one, decrement gumballs, return true
    READY --> SOLD_OUT: turnCrank() [gumballs == 1] / dispense one, decrement gumballs, return true
    READY --> READY: refill(n) [n > 0] / add n gumballs, return true

    SOLD_OUT --> SOLD_OUT: insertCoin() [always] / return coin, return false
    SOLD_OUT --> SOLD_OUT: ejectCoin() [always] / ignore event, return false
    SOLD_OUT --> SOLD_OUT: turnCrank() [always] / ignore event, return false
    SOLD_OUT --> IDLE: refill(n) [n > 0] / add n gumballs, return true
```

`refill(n)` үйлдэлд `n <= 0` бол машины төлөв болон үлдэгдлийг өөрчлөхгүй, `false` буцаана. Энэ нь дээрх 13 үндсэн үйл явдлын шилжилтээс тусад нь авч үзэх хүчингүй оролтын зан төлөв юм.
