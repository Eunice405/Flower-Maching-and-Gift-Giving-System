package com.flowergift;

import com.flowergift.model.Flower;
import com.flowergift.model.Gift;
import com.flowergift.model.GiftItem;
import com.flowergift.model.Recipient;
import com.flowergift.store.DataStore;
import com.flowergift.util.ConsoleUI;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.stream.Collectors;

public class App {
    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI(new Scanner(System.in));
        DataStore store = new DataStore(Paths.get("data.json"));
        store.loadOrInit();
        while (true) {
            ui.println(ConsoleUI.Color.bold() + ConsoleUI.Color.cyan() + "Flower Matching and Gift Giving System" + ConsoleUI.Color.reset());
            ui.println("1. Flowers");
            ui.println("2. Recipients");
            ui.println("3. Gifts");
            ui.println("4. Search/Filter");
            ui.println("5. Statistics");
            ui.println("6. Toggle Colors");
            ui.println("0. Save & Exit");
            int c = ui.promptInt("Choose: ", 0, 6);
            if (c == 0) {
                store.save();
                ui.println(ConsoleUI.Color.green() + "Saved" + ConsoleUI.Color.reset());
                break;
            }
            if (c == 6) {
                ConsoleUI.Color.enabled = !ConsoleUI.Color.enabled;
                continue;
            }
            if (c == 1) flowersMenu(ui, store);
            if (c == 2) recipientsMenu(ui, store);
            if (c == 3) giftsMenu(ui, store);
            if (c == 4) searchMenu(ui, store);
            if (c == 5) statsMenu(ui, store);
        }
    }

    private static void flowersMenu(ConsoleUI ui, DataStore store) {
        while (true) {
            ui.println(ConsoleUI.Color.yellow() + "Flowers" + ConsoleUI.Color.reset());
            ui.println("1. List");
            ui.println("2. Add");
            ui.println("3. Edit");
            ui.println("4. Delete");
            ui.println("5. Search by name");
            ui.println("6. Filter by color");
            ui.println("0. Back");
            int c = ui.promptInt("Choose: ", 0, 6);
            if (c == 0) return;
            if (c == 1) listFlowers(ui, store);
            if (c == 2) addFlower(ui, store);
            if (c == 3) editFlower(ui, store);
            if (c == 4) deleteFlower(ui, store);
            if (c == 5) searchFlowers(ui, store);
            if (c == 6) filterFlowers(ui, store);
        }
    }

    private static void recipientsMenu(ConsoleUI ui, DataStore store) {
        while (true) {
            ui.println(ConsoleUI.Color.yellow() + "Recipients" + ConsoleUI.Color.reset());
            ui.println("1. List");
            ui.println("2. Add");
            ui.println("3. Edit");
            ui.println("4. Delete");
            ui.println("5. Search by name");
            ui.println("0. Back");
            int c = ui.promptInt("Choose: ", 0, 5);
            if (c == 0) return;
            if (c == 1) listRecipients(ui, store);
            if (c == 2) addRecipient(ui, store);
            if (c == 3) editRecipient(ui, store);
            if (c == 4) deleteRecipient(ui, store);
            if (c == 5) searchRecipients(ui, store);
        }
    }

    private static void giftsMenu(ConsoleUI ui, DataStore store) {
        while (true) {
            ui.println(ConsoleUI.Color.yellow() + "Gifts" + ConsoleUI.Color.reset());
            ui.println("1. List");
            ui.println("2. Add");
            ui.println("3. Edit");
            ui.println("4. Delete");
            ui.println("5. Search by name");
            ui.println("0. Back");
            int c = ui.promptInt("Choose: ", 0, 5);
            if (c == 0) return;
            if (c == 1) listGifts(ui, store);
            if (c == 2) addGift(ui, store);
            if (c == 3) editGift(ui, store);
            if (c == 4) deleteGift(ui, store);
            if (c == 5) searchGifts(ui, store);
        }
    }

    private static void searchMenu(ConsoleUI ui, DataStore store) {
        ui.println(ConsoleUI.Color.blue() + "Search/Filter" + ConsoleUI.Color.reset());
        ui.println("1. Flowers name contains");
        ui.println("2. Flowers by price range");
        ui.println("3. Gifts by recipient name");
        ui.println("0. Back");
        int c = ui.promptInt("Choose: ", 0, 3);
        if (c == 0) return;
        if (c == 1) searchFlowers(ui, store);
        if (c == 2) filterFlowersByPrice(ui, store);
        if (c == 3) searchGiftsByRecipient(ui, store);
    }

    private static void statsMenu(ConsoleUI ui, DataStore store) {
        ui.println(ConsoleUI.Color.magenta() + "Statistics" + ConsoleUI.Color.reset());
        double inventory = store.flowers().stream().mapToDouble(f -> f.getPrice() * f.getStock()).sum();
        ui.println("Inventory value: " + inventory);
        Flower maxFlower = store.flowers().stream().max(Comparator.comparingDouble(Flower::getPrice)).orElse(null);
        if (maxFlower != null) ui.println("Highest priced flower: " + maxFlower.getName() + " " + maxFlower.getPrice());
        Gift maxGift = store.gifts().stream().max(Comparator.comparingDouble(g -> g.totalCost(store.flowers()))).orElse(null);
        if (maxGift != null) ui.println("Highest cost gift: " + maxGift.getName() + " " + maxGift.totalCost(store.flowers()));
        Recipient topRecipient = store.recipients().stream().max(Comparator.comparingDouble(r -> store.gifts().stream().filter(g -> g.getRecipientId() == r.getId()).mapToDouble(g -> g.totalCost(store.flowers())).sum())).orElse(null);
        if (topRecipient != null) ui.println("Top recipient by gift value: " + topRecipient.getName());
    }

    private static void listFlowers(ConsoleUI ui, DataStore store) {
        for (Flower f : store.flowers()) ui.println(f.getId() + " " + f.getName() + " " + f.getColor() + " " + f.getPrice() + " " + f.getStock());
    }

    private static void addFlower(ConsoleUI ui, DataStore store) {
        String name = ui.promptString("Name: ");
        String color = ui.promptString("Color: ");
        double price = ui.promptDouble("Price: ", 0, 100000);
        int stock = ui.promptInt("Stock: ", 0, 1000000);
        int id = store.nextFlowerId();
        store.flowers().add(new Flower(id, name, color, price, stock));
        ui.println(ConsoleUI.Color.green() + "Added" + ConsoleUI.Color.reset());
    }

    private static void editFlower(ConsoleUI ui, DataStore store) {
        int id = ui.promptInt("Flower id: ", 1, Integer.MAX_VALUE);
        Flower f = store.findFlower(id).orElse(null);
        if (f == null) { ui.println(ConsoleUI.Color.red() + "Not found" + ConsoleUI.Color.reset()); return; }
        String name = ui.promptString("Name(" + f.getName() + "): ");
        String color = ui.promptString("Color(" + f.getColor() + "): ");
        double price = ui.promptDouble("Price(" + f.getPrice() + "): ", 0, 100000);
        int stock = ui.promptInt("Stock(" + f.getStock() + "): ", 0, 1000000);
        f.setName(name);
        f.setColor(color);
        f.setPrice(price);
        f.setStock(stock);
        ui.println(ConsoleUI.Color.green() + "Updated" + ConsoleUI.Color.reset());
    }

    private static void deleteFlower(ConsoleUI ui, DataStore store) {
        int id = ui.promptInt("Flower id: ", 1, Integer.MAX_VALUE);
        Flower f = store.findFlower(id).orElse(null);
        if (f == null) { ui.println(ConsoleUI.Color.red() + "Not found" + ConsoleUI.Color.reset()); return; }
        boolean ok = ui.promptYesNo("Confirm delete? (y/n): ");
        if (ok) {
            store.flowers().remove(f);
            ui.println(ConsoleUI.Color.green() + "Deleted" + ConsoleUI.Color.reset());
        }
    }

    private static void searchFlowers(ConsoleUI ui, DataStore store) {
        String q = ui.promptString("Name contains: ");
        String s = q.toLowerCase(Locale.ROOT);
        List<Flower> res = store.flowers().stream().filter(f -> f.getName().toLowerCase(Locale.ROOT).contains(s)).collect(Collectors.toList());
        for (Flower f : res) ui.println(f.getId() + " " + f.getName() + " " + f.getColor() + " " + f.getPrice() + " " + f.getStock());
    }

    private static void filterFlowers(ConsoleUI ui, DataStore store) {
        String color = ui.promptString("Color: ");
        List<Flower> res = store.flowers().stream().filter(f -> f.getColor().equalsIgnoreCase(color)).collect(Collectors.toList());
        for (Flower f : res) ui.println(f.getId() + " " + f.getName() + " " + f.getColor() + " " + f.getPrice() + " " + f.getStock());
    }

    private static void filterFlowersByPrice(ConsoleUI ui, DataStore store) {
        double min = ui.promptDouble("Min price: ", 0, 100000);
        double max = ui.promptDouble("Max price: ", min, 100000);
        List<Flower> res = store.flowers().stream().filter(f -> f.getPrice() >= min && f.getPrice() <= max).collect(Collectors.toList());
        for (Flower f : res) ui.println(f.getId() + " " + f.getName() + " " + f.getColor() + " " + f.getPrice() + " " + f.getStock());
    }

    private static void listRecipients(ConsoleUI ui, DataStore store) {
        for (Recipient r : store.recipients()) ui.println(r.getId() + " " + r.getName() + " " + r.getBudget() + " " + String.join("/", r.getFavoriteColors()));
    }

    private static void addRecipient(ConsoleUI ui, DataStore store) {
        String name = ui.promptString("Name: ");
        List<String> colors = ui.promptStringList("Favorite colors(comma): ", ",");
        double budget = ui.promptDouble("Budget: ", 0, 100000);
        String notes = ui.promptString("Notes: ");
        int id = store.nextRecipientId();
        store.recipients().add(new Recipient(id, name, colors, budget, notes));
        ui.println(ConsoleUI.Color.green() + "Added" + ConsoleUI.Color.reset());
    }

    private static void editRecipient(ConsoleUI ui, DataStore store) {
        int id = ui.promptInt("Recipient id: ", 1, Integer.MAX_VALUE);
        Recipient r = store.findRecipient(id).orElse(null);
        if (r == null) { ui.println(ConsoleUI.Color.red() + "Not found" + ConsoleUI.Color.reset()); return; }
        String name = ui.promptString("Name(" + r.getName() + "): ");
        List<String> colors = ui.promptStringList("Favorite colors(" + String.join("/", r.getFavoriteColors()) + ") comma: ", ",");
        double budget = ui.promptDouble("Budget(" + r.getBudget() + "): ", 0, 100000);
        String notes = ui.promptString("Notes(" + r.getNotes() + "): ");
        r.setName(name);
        r.setFavoriteColors(colors);
        r.setBudget(budget);
        r.setNotes(notes);
        ui.println(ConsoleUI.Color.green() + "Updated" + ConsoleUI.Color.reset());
    }

    private static void deleteRecipient(ConsoleUI ui, DataStore store) {
        int id = ui.promptInt("Recipient id: ", 1, Integer.MAX_VALUE);
        Recipient r = store.findRecipient(id).orElse(null);
        if (r == null) { ui.println(ConsoleUI.Color.red() + "Not found" + ConsoleUI.Color.reset()); return; }
        boolean ok = ui.promptYesNo("Confirm delete? (y/n): ");
        if (ok) {
            store.recipients().remove(r);
            store.gifts().removeIf(g -> g.getRecipientId() == id);
            ui.println(ConsoleUI.Color.green() + "Deleted" + ConsoleUI.Color.reset());
        }
    }

    private static void searchRecipients(ConsoleUI ui, DataStore store) {
        String q = ui.promptString("Name contains: ");
        String s = q.toLowerCase(Locale.ROOT);
        List<Recipient> res = store.recipients().stream().filter(r -> r.getName().toLowerCase(Locale.ROOT).contains(s)).collect(Collectors.toList());
        for (Recipient r : res) ui.println(r.getId() + " " + r.getName() + " " + r.getBudget() + " " + String.join("/", r.getFavoriteColors()));
    }

    private static void listGifts(ConsoleUI ui, DataStore store) {
        for (Gift g : store.gifts()) ui.println(g.getId() + " " + g.getName() + " " + g.getRecipientId() + " " + g.totalCost(store.flowers()));
    }

    private static void addGift(ConsoleUI ui, DataStore store) {
        String name = ui.promptString("Name: ");
        int recipientId = ui.promptInt("Recipient id: ", 1, Integer.MAX_VALUE);
        Recipient r = store.findRecipient(recipientId).orElse(null);
        if (r == null) { ui.println(ConsoleUI.Color.red() + "Recipient not found" + ConsoleUI.Color.reset()); return; }
        List<GiftItem> items = new ArrayList<>();
        while (true) {
            int flowerId = ui.promptInt("Flower id: ", 1, Integer.MAX_VALUE);
            Flower f = store.findFlower(flowerId).orElse(null);
            if (f == null) { ui.println(ConsoleUI.Color.red() + "Flower not found" + ConsoleUI.Color.reset()); continue; }
            int qty = ui.promptInt("Quantity: ", 1, 100000);
            items.add(new GiftItem(flowerId, qty));
            boolean more = ui.promptYesNo("Add more? (y/n): ");
            if (!more) break;
        }
        String occasion = ui.promptString("Occasion: ");
        String message = ui.promptString("Message: ");
        int id = store.nextGiftId();
        Gift g = new Gift(id, name, recipientId, items, occasion, message);
        double cost = g.totalCost(store.flowers());
        if (cost > r.getBudget()) {
            ui.println(ConsoleUI.Color.yellow() + "Warning: over budget" + ConsoleUI.Color.reset());
        }
        store.gifts().add(g);
        ui.println(ConsoleUI.Color.green() + "Added" + ConsoleUI.Color.reset());
    }

    private static void editGift(ConsoleUI ui, DataStore store) {
        int id = ui.promptInt("Gift id: ", 1, Integer.MAX_VALUE);
        Gift g = store.findGift(id).orElse(null);
        if (g == null) { ui.println(ConsoleUI.Color.red() + "Not found" + ConsoleUI.Color.reset()); return; }
        String name = ui.promptString("Name(" + g.getName() + "): ");
        int recipientId = ui.promptInt("Recipient id(" + g.getRecipientId() + "): ", 1, Integer.MAX_VALUE);
        String occasion = ui.promptString("Occasion(" + g.getOccasion() + "): ");
        String message = ui.promptString("Message(" + g.getMessage() + "): ");
        List<GiftItem> items = new ArrayList<>();
        while (true) {
            int flowerId = ui.promptInt("Flower id: ", 1, Integer.MAX_VALUE);
            Flower f = store.findFlower(flowerId).orElse(null);
            if (f == null) { ui.println(ConsoleUI.Color.red() + "Flower not found" + ConsoleUI.Color.reset()); continue; }
            int qty = ui.promptInt("Quantity: ", 1, 100000);
            items.add(new GiftItem(flowerId, qty));
            boolean more = ui.promptYesNo("Add more? (y/n): ");
            if (!more) break;
        }
        g.setName(name);
        g.setRecipientId(recipientId);
        g.setOccasion(occasion);
        g.setMessage(message);
        g.setItems(items);
        ui.println(ConsoleUI.Color.green() + "Updated" + ConsoleUI.Color.reset());
    }

    private static void deleteGift(ConsoleUI ui, DataStore store) {
        int id = ui.promptInt("Gift id: ", 1, Integer.MAX_VALUE);
        Gift g = store.findGift(id).orElse(null);
        if (g == null) { ui.println(ConsoleUI.Color.red() + "Not found" + ConsoleUI.Color.reset()); return; }
        boolean ok = ui.promptYesNo("Confirm delete? (y/n): ");
        if (ok) {
            store.gifts().remove(g);
            ui.println(ConsoleUI.Color.green() + "Deleted" + ConsoleUI.Color.reset());
        }
    }

    private static void searchGifts(ConsoleUI ui, DataStore store) {
        String q = ui.promptString("Name contains: ");
        String s = q.toLowerCase(Locale.ROOT);
        List<Gift> res = store.gifts().stream().filter(g -> g.getName().toLowerCase(Locale.ROOT).contains(s)).collect(Collectors.toList());
        for (Gift g : res) ui.println(g.getId() + " " + g.getName() + " " + g.getRecipientId() + " " + g.totalCost(store.flowers()));
    }

    private static void searchGiftsByRecipient(ConsoleUI ui, DataStore store) {
        String q = ui.promptString("Recipient name contains: ");
        String s = q.toLowerCase(Locale.ROOT);
        List<Integer> rids = store.recipients().stream().filter(r -> r.getName().toLowerCase(Locale.ROOT).contains(s)).map(Recipient::getId).collect(Collectors.toList());
        List<Gift> res = store.gifts().stream().filter(g -> rids.contains(g.getRecipientId())).collect(Collectors.toList());
        for (Gift g : res) ui.println(g.getId() + " " + g.getName() + " " + g.getRecipientId() + " " + g.totalCost(store.flowers()));
    }
}

