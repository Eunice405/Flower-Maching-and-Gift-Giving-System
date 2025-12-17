package com.flowergift;

import com.flowergift.model.Flower;
import com.flowergift.model.Gift;
import com.flowergift.store.DataStore;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

public class DataStoreTest {
    @Test
    public void testInitAndSave() throws Exception {
        Path dir = Files.createTempDirectory("datastore");
        Path hint = dir.resolve("data.json");
        DataStore ds = new DataStore(hint);
        ds.loadOrInit();
        Assertions.assertTrue(ds.flowers().size() > 0);
        ds.save();
        Assertions.assertTrue(Files.exists(dir.resolve("flowers.tsv")));
        Assertions.assertTrue(Files.exists(dir.resolve("recipients.tsv")));
        Assertions.assertTrue(Files.exists(dir.resolve("gifts.tsv")));
    }

    @Test
    public void testGiftTotal() {
        DataStore ds = new DataStore(Path.of("data"));
        ds.loadOrInit();
        Gift g = ds.gifts().get(0);
        double cost = g.totalCost(ds.flowers());
        Assertions.assertTrue(cost > 0);
        Flower f = ds.flowers().get(0);
        Assertions.assertTrue(f.getPrice() > 0);
    }
}

