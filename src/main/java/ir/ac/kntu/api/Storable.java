package ir.ac.kntu.api;

//Only for changing the type of the data not for saving(Saving should be done in file repository)
public interface Storable {
    //Make the data into String

    String toFileString();

    //Read the data from a StringLine

    void fromFileString(String data);
}
