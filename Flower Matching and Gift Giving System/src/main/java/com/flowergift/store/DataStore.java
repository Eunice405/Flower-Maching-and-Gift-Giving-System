package com.flowergift.store;

import com.flowergift.model.Flower;
import com.flowergift.model.Gift;
import com.flowergift.model.GiftItem;
import com.flowergift.model.Recipient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataStore {
    public static class Snapshot {
        public List<Flower> flowers = new ArrayList<>();
        public List<Recipient> recipients = new ArrayList<>();
        public List<Gift> gifts = new ArrayList<>();
    }

    private final Path baseDir;
    private final Snapshot data = new Snapshot();

    public DataStore(Path file) {
        this.baseDir = file.getParent() == null ? Path.of(".") : file.getParent();
    }

    public void loadOrInit() {
        Path fFile = baseDir.resolve("flowers.tsv");
        Path rFile = baseDir.resolve("recipients.tsv");
        Path gFile = baseDir.resolve("gifts.tsv");
        if (Files.exists(fFile) && Files.exists(rFile) && Files.exists(gFile)) {
            try {
                readFlowers(fFile);
                readRecipients(rFile);
                readGifts(gFile);
            } catch (IOException e) {
                initSeed();
                save();
            }
        } else {
            initSeed();
            save();
        }
    }

    public void save() {
        try {
            Files.createDirectories(baseDir);
            writeFlowers(baseDir.resolve("flowers.tsv"));
            writeRecipients(baseDir.resolve("recipients.tsv"));
            writeGifts(baseDir.resolve("gifts.tsv"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void initSeed() {
        data.flowers.clear();
        data.recipients.clear();
        data.gifts.clear();
        data.flowers.add(new Flower(1, "Rose", "Red", 5.5, 100));
        data.flowers.add(new Flower(2, "Tulip", "Yellow", 3.2, 80));
        data.flowers.add(new Flower(3, "Lily", "White", 4.8, 60));
        List<String> c1 = new ArrayList<>();
        c1.add("Red");
        c1.add("White");
        List<String> c2 = new ArrayList<>();
        c2.add("Yellow");
        data.recipients.add(new Recipient(1, "Alice", c1, 40, "None"));
        data.recipients.add(new Recipient(2, "Bob", c2, 25, "Pollen sensitive"));
        List<GiftItem> gi1 = new ArrayList<>();
        gi1.add(new GiftItem(1, 3));
        gi1.add(new GiftItem(3, 2));
        data.gifts.add(new Gift(1, "Romantic Pack", 1, gi1, "Birthday", "Best wishes"));
    }

    private void readFlowers(Path p) throws IOException {
        data.flowers.clear();
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            String[] cols = t.split("\t");
            int id = Integer.parseInt(cols[0]);
            String name = cols[1];
            String color = cols[2];
            double price = Double.parseDouble(cols[3]);
            int stock = Integer.parseInt(cols[4]);
            data.flowers.add(new Flower(id, name, color, price, stock));
        }
    }

    private void writeFlowers(Path p) throws IOException {
        List<String> lines = data.flowers.stream()
                .map(f -> f.getId() + "\t" + f.getName() + "\t" + f.getColor() + "\t" + f.getPrice() + "\t" + f.getStock())
                .collect(Collectors.toList());
        Files.write(p, lines, StandardCharsets.UTF_8);
    }

    private void readRecipients(Path p) throws IOException {
        data.recipients.clear();
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            String[] cols = t.split("\t");
            int id = Integer.parseInt(cols[0]);
            String name = cols[1];
            List<String> colors = new ArrayList<>();
            if (!cols[2].isEmpty()) {
                for (String c : cols[2].split(";")) {
                    String cc = c.trim();
                    if (!cc.isEmpty()) colors.add(cc);
                }
            }
            double budget = Double.parseDouble(cols[3]);
            String notes = cols.length > 4 ? cols[4] : "";
            data.recipients.add(new Recipient(id, name, colors, budget, notes));
        }
    }

    private void writeRecipients(Path p) throws IOException {
        List<String> lines = data.recipients.stream()
                .map(r -> r.getId() + "\t" + r.getName() + "\t" + String.join(";", r.getFavoriteColors()) + "\t" + r.getBudget() + "\t" + (r.getNotes() == null ? "" : r.getNotes()))
                .collect(Collectors.toList());
        Files.write(p, lines, StandardCharsets.UTF_8);
    }

    private void readGifts(Path p) throws IOException {
        data.gifts.clear();
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            String[] cols = t.split("\t");
            int id = Integer.parseInt(cols[0]);
            String name = cols[1];
            int recipientId = Integer.parseInt(cols[2]);
            String occasion = cols.length > 3 ? cols[3] : "";
            String message = cols.length > 4 ? cols[4] : "";
            List<GiftItem> items = new ArrayList<>();
            if (cols.length > 5 && !cols[5].isEmpty()) {
                for (String pair : cols[5].split(";")) {
                    String[] kv = pair.split(":");
                    if (kv.length == 2) {
                        int fid = Integer.parseInt(kv[0]);
                        int qty = Integer.parseInt(kv[1]);
                        items.add(new GiftItem(fid, qty));
                    }
                }
            }
            data.gifts.add(new Gift(id, name, recipientId, items, occasion, message));
        }
    }

    private void writeGifts(Path p) throws IOException {
        List<String> lines = data.gifts.stream()
                .map(g -> {
                    String items = g.getItems() == null ? "" : g.getItems().stream().map(i -> i.getFlowerId() + ":" + i.getQuantity()).collect(Collectors.joining(";"));
                    return g.getId() + "\t" + g.getName() + "\t" + g.getRecipientId() + "\t" + (g.getOccasion() == null ? "" : g.getOccasion()) + "\t" + (g.getMessage() == null ? "" : g.getMessage()) + "\t" + items;
                })
                .collect(Collectors.toList());
        Files.write(p, lines, StandardCharsets.UTF_8);
    }

    public List<Flower> flowers() { return data.flowers; }
    public List<Recipient> recipients() { return data.recipients; }
    public List<Gift> gifts() { return data.gifts; }

    public int nextFlowerId() {
        return data.flowers.stream().map(Flower::getId).max(Comparator.naturalOrder()).orElse(0) + 1;
    }
    public int nextRecipientId() {
        return data.recipients.stream().map(Recipient::getId).max(Comparator.naturalOrder()).orElse(0) + 1;
    }
    public int nextGiftId() {
        return data.gifts.stream().map(Gift::getId).max(Comparator.naturalOrder()).orElse(0) + 1;
    }

    public Optional<Flower> findFlower(int id) {
        return data.flowers.stream().filter(f -> f.getId() == id).findFirst();
    }
    public Optional<Recipient> findRecipient(int id) {
        return data.recipients.stream().filter(r -> r.getId() == id).findFirst();
    }
    public Optional<Gift> findGift(int id) {
        return data.gifts.stream().filter(g -> g.getId() == id).findFirst();
    }
}

