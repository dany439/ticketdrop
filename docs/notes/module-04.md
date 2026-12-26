# Module 4: Prove it

## 1. Why does 0.1 + 0.2 justify BigDecimal for Money, and which rounding mode did you choose?

BigDecimal gets rid of the rounding errors caused by floating point arithmetic, so 0.1 + 0.2 comes out to 0.3 and not 0.300...004. This lets calculations become more precise when handling money.

I used the `HALF_UP` rounding mode, so 12.004 = 12 and 12.685 comes out 12.69. This means that there is no significant money lost on our side.

## 2. Should Order hold an Event or an eventId? Why?

Order should hold an `eventId`, because it doesn't need access to the object from the class, just a reference to it.

Order and Event are separate aggregates. If someone has access to an order that holds the Event, he will be able to do things to the event that he shouldn't.

## 3. Which SOLID principle lets you add a group discount without editing existing code?

It is the O, open/closed: open for extension, closed for modification.

Like we added a class and we did not modify the already existing class, we choose between the classes given the enum value. We did modify some code, but the class is still unchanged, so if someone doesn't know about early bird and promo code, his code will still work like normal.
