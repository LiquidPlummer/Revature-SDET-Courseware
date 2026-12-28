# XPath

**XPath** is a language for describing where elements are in a page. It can do some things that CSS selectors can't, including finding an element by its text.

We'll use this table of orders for the examples:

```html
<table id="orders">
  <tbody>
    <tr><td>1001</td><td>Shipped</td><td><button>Track</button></td></tr>
    <tr><td>1002</td><td>Placed</td><td><button>Cancel</button></td></tr>
    <tr><td>1003</td><td>Placed</td><td><button disabled>Cancel</button></td></tr>
  </tbody>
</table>
```
*Three orders, each with a number, a status and a button. Order 1003 can't be canceled.*

## Absolute and Relative Paths

An **absolute** XPath starts with `/` and lists every step from the top of the page:

```
/html/body/table/tbody/tr[2]/td[2]
```
*The status of the second order, by its full path.*

A **relative** XPath starts with `//`, which means "anywhere in the page":

```
//table[@id='orders']//tr[2]/td[2]
```
*The same cell, starting from the table.*

An absolute path depends on every element above the one we want. If someone wraps the table in a `<div>`, the path no longer matches, even though the table itself hasn't changed. A relative path starts close to the element, so changes elsewhere in the page don't affect it.

Browser developer tools can copy an element's XPath for us. The result is often a long path full of positions, so it's better to write our own.

## Finding by Text

Conditions go in square brackets. `@` refers to an attribute, and `text()` to the text directly inside the element:

| Expression | Matches |
| :--- | :--- |
| `//table[@id='orders']` | The table whose id is `orders` |
| `//td[text()='1002']` | The cell whose text is exactly `1002` |
| `//button[text()='Track']` | The button that says Track |

An exact match includes any spaces and line breaks in the HTML, even ones we can't see on the page. `normalize-space()` removes them from both ends, so `//td[normalize-space()='1002']` also matches a cell written as `<td> 1002 </td>`.

## Finding by Relationship

Often the element we want has nothing special about it, but it's near something that does. The two Cancel buttons are alike, and only the order number tells us which is which. We can start from the number and move to the button:

```java
driver.findElement(By.xpath("//tr[td[text()='1002']]//button")).click();
```
*Finds the row that has a cell with the text `1002`, then the button inside that row.*

A condition can contain a path, as it does here. `tr[td[...]]` means "a row that has such a cell".

We can also move from one element to another by naming the relationship:

| Expression | Moves to |
| :--- | :--- |
| `//td[text()='1002']/following-sibling::td[1]` | The next cell in the same row, which holds the status |
| `//td[text()='Shipped']/preceding-sibling::td` | The cell before it, which holds the order number |
| `//button[text()='Track']/ancestor::tr` | The row that contains the button |
| `//td[text()='1002']/..` | The parent, which is also the row |

This is what makes XPath a good fit for tables. The test names the order it cares about, and it still works if the rows are sorted differently.

## Functions and Operators

A simple expression often matches too much. Adding conditions narrows it down:

| Expression | Matches |
| :--- | :--- |
| `//button[text()='Cancel' and not(@disabled)]` | Cancel buttons that aren't disabled |
| `//td[text()='Placed' or text()='Shipped']` | Cells with either status |
| `//tr[td[text()='Placed'] and .//button[not(@disabled)]]` | Rows for placed orders that can still be canceled |
| `//button[starts-with(text(), 'Can')]` | Buttons whose text starts with "Can" |
| `//td[contains(text(), '100')]` | Cells whose text contains "100" |

The dot in `.//button` means "inside this row". Without it, `//button` would search the whole page again.

### Partial Matches

Matching part of a value is more reliable when only part of it is stable:

- An id such as `total-8f3a`, where the ending is generated. `starts-with(@id, 'total-')` keeps working.
- Text that includes something variable, such as "Welcome back, Sam". `contains(text(), 'Welcome back')` works for any customer.
- An element with several classes, where we care about one.

The risk is matching more than we meant to. `starts-with(@id, 'total-')` also matches `total-savings`, and `contains(text(), 'Placed')` also matches "Not Placed". `findElement` returns the first match without mentioning the others, so the test may check the wrong element and still pass. It's worth using `findElements` while writing the locator to see how many there are.

## Position and Grouping

A number in brackets selects by position, starting from 1. What it counts depends on the grouping:

| Expression | Matches |
| :--- | :--- |
| `//tr/td[1]` | The first cell **of each row**: 1001, 1002 and 1003 |
| `(//tr/td)[1]` | The first cell **in the whole table**: 1001 |

Without parentheses, `[1]` belongs to the `td` step, so it's applied separately inside every row. With parentheses, all of the cells are collected first, and then one is picked.

This causes trouble with positions such as `//button[2]`. It looks like "the second button on the page", but it means "a button that's the second button inside its parent". In our table, each button is alone in its cell, so nothing matches. The second button on the page is `(//button)[2]`.

## XPath or CSS

| | CSS selector | XPath |
| :--- | :--- | :--- |
| **By attribute** | Yes, in short form: `#orders` | Yes, but longer: `//*[@id='orders']` |
| **By text** | No | Yes |
| **Movement** | Down, and to elements that come later beside it | Any direction, including up to a parent and back to an earlier one |
| **Reading it** | Familiar to anyone who writes style sheets | Harder to read as it grows |

What decides it is how the element can be identified. If it has an id or another reliable attribute, that or a CSS selector is simpler. If it can only be recognized by its text, or by something next to it or inside it, XPath is the better fit.

Newer browsers also support `:has()` in CSS, as in `tr:has(button[disabled])`, which finds a row by what's inside it. It still can't look for text.

Text has its own weakness. It changes when someone rewords a button, and it's different in every language the application supports.
