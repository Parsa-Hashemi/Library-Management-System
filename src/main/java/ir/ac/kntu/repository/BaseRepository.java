package ir.ac.kntu.repository;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.DuplicateDataException;
import ir.ac.kntu.api.SoftDeletable;
import ir.ac.kntu.model.items.Item;


import java.util.ArrayList;

public class BaseRepository<T> {

    private ArrayList<T> data = new ArrayList<>();
    private final String hello;

    public BaseRepository(String hello) {
        this.hello=hello;
        //Default
    }

    public void add(T datum)  {
        if (data.contains(datum)) {
            if (datum instanceof SoftDeletable && !((SoftDeletable) datum).isActive()) {
                ((SoftDeletable) datum).setActive(true);
                return;

            }
            throw new DuplicateDataException("This data already exists and is active!");
        }
        data.add(datum);
    }

    public ArrayList<T> getAll() {
        return new ArrayList<>(data);
    }

    public ArrayList<T> getValid() {
        ArrayList<T> activeData = new ArrayList<>();
        for (T datum : data) {
            boolean isSoftDeletable = (datum instanceof SoftDeletable);
            boolean isActive = !isSoftDeletable || ((SoftDeletable) datum).isActive();
            if (isActive) {
                activeData.add(datum);
            }
        }
        return activeData;
    }

    public void replace(T currentValue, T newValue) {
        int index = data.indexOf(currentValue);
        if (index < 0) {
            throw new DataNotFoundException("Data not found!");
        }
        data.set(index, newValue);
    }

    public void remove(T datum) throws DataNotFoundException {
        if (!data.contains(datum)) {
            throw new DataNotFoundException("Data not found!");
        }
        if (datum instanceof SoftDeletable) {
            ((SoftDeletable) datum).setActive(false);
        }
    }

    public ArrayList<T> getUnavailableData() {
        ArrayList<T> unavailableData = new ArrayList<>();
        for (T datum : data) {
            if (datum instanceof Item) {
                Item item = (Item) datum;
                if (!item.isActive() || item.getCopiesAvailable() == 0) {
                    unavailableData.add(datum);
                }
            } else if (datum instanceof SoftDeletable && !((SoftDeletable) datum).isActive()) {
                unavailableData.add(datum);
            }
        }
        return unavailableData;
    }

    public String getHello(){
        return hello;
    }
}
