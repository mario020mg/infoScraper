package com.infoscraper;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class App {
    public static void main(String[] args) throws InterruptedException, IOException {
        Random rnd = new Random();
        Playwright playwright = Playwright.create();

        int width = 1100 + rnd.nextInt(400);
        int height = 700 + rnd.nextInt(300);

        Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setArgs(Arrays.asList("--disable-blink-features=AutomationControlled"))
        );

        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions()
                        .setViewportSize(width, height)
                        .setUserAgent(
                                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 " +
                                        "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                        )
        );

        Page page = context.newPage();
        page.addInitScript("Object.defineProperty(navigator, 'webdriver', { get: () => undefined })");
        page.navigate("https://www.infojobs.net/ofertas-trabajo/programador.aspx");
        page.waitForLoadState(LoadState.LOAD);

        Locator btn = page.locator("#didomi-notice-agree-button");
        btn.waitFor();
        btn.click();

        Set<String> seen = new HashSet<>();
        JSONArray jobs = new JSONArray();
while (true) {

    // STOP IF ENTER IS PRESSED → SAVE JSON AND EXIT
    try {
        if (System.in.available() > 0) {
            System.out.println("Stopping and saving JSON...");
            try (FileWriter file = new FileWriter("jobs.json")) {
                file.write(jobs.toString(4));
            }
            System.out.println("Saved " + jobs.length() + " jobs to jobs.json");
            break;
        }
    } catch (IOException ignored) {}

    // SCROLL DOWN
   while (true) {

    // Check if user pressed ENTER
    if (System.in.available() > 0) {
        System.out.println("Stopped by user.");
        break;
    }

    // SCROLL DOWN
    while (true) {
        if (System.in.available() > 0) {
            System.out.println("Stopped by user during scroll.");
            break;
        }

        int scrollY = ((Number) page.evaluate("() => window.scrollY")).intValue();
        int innerHeight = ((Number) page.evaluate("() => window.innerHeight")).intValue();
        int scrollHeight = ((Number) page.evaluate("() => document.body.scrollHeight")).intValue();

        if (scrollY + innerHeight >= scrollHeight) break;

        int scrollAmount = 300 + rnd.nextInt(300);
        page.evaluate("y => window.scrollBy(0, y)", scrollAmount);
        Thread.sleep(800 + rnd.nextInt(1200));
    }

    // Stop scroll by user
    if (System.in.available() > 0) break;

    // SCRAPE PAGE
    List<ElementHandle> titles = page.querySelectorAll("ul.ij-List li h2 a");

    for (ElementHandle t : titles) {
        String title = t.innerText().trim();
        if (seen.contains(title)) continue;

        String link = t.getAttribute("href");
        String desc = "";
        ElementHandle descEl = t.evaluateHandle(
                "el => el.closest('li').querySelector('.ij-OfferCardContent-description-description')"
        ).asElement();
        if (descEl != null) desc = descEl.innerText().trim();

        JSONObject job = new JSONObject();
        job.put("title", title);
        job.put("link", link);
        job.put("description", desc);

        jobs.put(job);
        seen.add(title);
        System.out.println(title);
    }

    // TRY NEXT PAGE — FAIL = END
    try {
        Locator nextBtn = page.locator("button:has-text('Siguiente')");
        nextBtn.first().click();
        page.waitForLoadState();
        Thread.sleep(1200);
    } catch (Exception e) {
        System.out.println("No next page (or failing button). Stopping.");
        break;
    }
}

// ALWAYS SAVE JSON HERE — NO MATTER WHY LOOP ENDED
try (FileWriter file = new FileWriter("jobs.json")) {
    file.write(jobs.toString(4));
}
System.out.println("Saved " + jobs.length() + " jobs to jobs.json");
}}
}


