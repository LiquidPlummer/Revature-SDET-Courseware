# Requirements

## Shipping cost

`ShippingCalculator.cost(weightKg, express)` returns the cost of shipping a parcel, in whole dollars.

1. Standard shipping costs $5 for a parcel weighing up to and including 2 kg, and $9 for a heavier parcel.
2. Express shipping costs $10 more than standard shipping for the same parcel.
3. A weight of 0 kg or less is rejected with an `IllegalArgumentException` whose message is "Weight must be more than 0 kg".

## Loyalty points

`LoyaltyPoints.pointsFor(orderTotal, member)` returns the points a shopper earns for an order. Order totals are in whole dollars.

1. A shopper earns 1 point for every whole $10 of the order total. For example, a $25 order earns 2 points.
2. Members earn double points.
3. A negative order total is rejected with an `IllegalArgumentException` whose message is "Total cannot be negative".
