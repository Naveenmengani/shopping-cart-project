"""Run against a fresh local instance using Chrome and Python Playwright."""
from pathlib import Path
from playwright.sync_api import sync_playwright, expect
import os


def verify_stock_change(page):
    # Another client edits the product while the shopper has two copies in the cart.
    base = "http://127.0.0.1:8090/api/"
    token = page.request.get(base + "csrf").json()
    headers = {token["header"]: token["value"]}
    product = page.request.get(base + "products?name=Pocket").json()[0]
    url = base + "products/" + str(product["id"])
    original = {k: product[k] for k in ("name", "price", "brand", "category", "inventory")}
    assert page.request.put(url, headers=headers, data=original | {"inventory": 1}).ok
    card = page.locator("article").filter(has_text="Pocket journal")
    with page.expect_response(lambda r: "/api/cart/" in r.url and r.status == 409):
        page.get_by_role("button", name="Increase Pocket journal").click()
    expect(card).to_contain_text("1 in stock")
    expect(page.locator("#total")).to_have_text("₹149.50")
    expect(page.get_by_role("button", name="Add Pocket journal")).to_be_disabled()
    assert page.request.put(url, headers=headers, data=original).ok
    page.evaluate("window.dispatchEvent(new Event('focus'))")
    expect(card).to_contain_text("8 in stock")
    page.get_by_role("button", name="Increase Pocket journal").click()
    expect(page.locator("#total")).to_have_text("₹299.00")


def check_demo(browser, width):
    page = browser.new_page(viewport={"width": width, "height": 900})
    page.set_default_timeout(8000)
    calls = []
    page.on("request", lambda req: calls.append(req.url) if "/api/" in req.url else None)
    page.goto("http://127.0.0.1:8091/")
    expect(page.locator("article")).to_have_count(6)
    page.get_by_role("button", name="Add Pocket journal").click()
    page.get_by_role("button", name="Increase Pocket journal").click()
    expect(page.locator("#total")).to_have_text("₹299.00")
    page.locator("#search").fill("grid")
    expect(page.locator("article")).to_have_count(1)
    assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
    page.reload()
    expect(page.locator("article")).to_have_count(6)
    expect(page.locator("#total")).to_have_text("₹0.00")
    assert not calls, calls
    page.close()
    print(f"Static demo passed at {width}px without API requests")


def check(browser, width):
    page = browser.new_page(viewport={"width": width, "height": 900})
    errors = []
    page.on("pageerror", lambda error: errors.append(str(error)))
    page.set_default_timeout(10000)
    page.goto("http://127.0.0.1:8090/")
    page.locator("input[name=username]").fill("user")
    page.locator("input[name=password]").fill(os.environ["SPRING_SECURITY_USER_PASSWORD"])
    page.locator("button[type=submit]").click()
    if width == 1280:
        page.locator("#samples").click()
    expect(page.locator("article")).to_have_count(6)
    expect(page.locator("#total")).to_have_text("₹0.00")
    page.get_by_role("button", name="Add Pocket journal").click()
    page.get_by_role("button", name="Increase Pocket journal").click()
    expect(page.locator("#total")).to_have_text("₹299.00")
    page.reload()
    expect(page.locator("#total")).to_have_text("₹299.00")
    page.screenshot(path=f"previews/paperlane-{width}.png", full_page=True)
    if width == 1280:
        verify_stock_change(page)
    page.get_by_role("button", name="Remove Pocket journal").click()
    expect(page.locator("#total")).to_have_text("₹0.00")
    page.locator("#search").fill("grid")
    expect(page.locator("article")).to_have_count(1)
    if width == 375:
        page.locator("#new").click()
        for field, value in {"name": "Notes", "category": "Paper", "brand": "Test",
                             "price": "21.50", "inventory": "0"}.items():
            page.locator(f"input[name={field}]").fill(value)
        page.get_by_role("button", name="Save product").click()
        expect(page.get_by_text("Sold out")).to_be_disabled()
    assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
    assert not errors, errors
    page.close()
    print(f"Browser checks passed at {width}px")


with sync_playwright() as pw:
    Path("previews").mkdir(exist_ok=True)
    chrome = pw.chromium.launch(channel="chrome")
    try:
        for width in (1280, 375):
            check(chrome, width)
            check_demo(chrome, width)
    finally:
        chrome.close()
