import { type Locator, type Page } from '@playwright/test';

export class OrderPage {
  readonly summary: Locator;

  constructor(private readonly page: Page) {
    this.summary = page.getByRole('status');
  }

  async open() {
    await this.page.goto('order.html');
  }

  async placeOrder(name: string, quantity: string, delivery: string, giftWrap: boolean) {
    await this.page.getByLabel('Name').fill(name);
    await this.page.getByLabel('Quantity').fill(quantity);
    await this.page.getByLabel('Delivery').selectOption(delivery);
    if (giftWrap) {
      await this.page.getByLabel('Gift wrap').check();
    }
    await this.page.getByRole('button', { name: 'Place order' }).click();
  }
}
