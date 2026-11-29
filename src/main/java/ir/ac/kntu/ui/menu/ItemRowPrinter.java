package ir.ac.kntu.ui.menu;

import ir.ac.kntu.model.items.*;
import ir.ac.kntu.model.items.digitalresource.AudioBook;
import ir.ac.kntu.model.items.digitalresource.Ebook;
import ir.ac.kntu.ui.utils.ConsoleColors;

public class ItemRowPrinter {
    private String hello;

    public ItemRowPrinter(String hello) {
        this.hello = hello;
    }

    public void print(int index, Item item) {
        StringBuilder sb = new StringBuilder();
        sb.append(index).append(". ")
                .append(ConsoleColors.YELLOW).append(item.getId()).append(ConsoleColors.RESET)
                .append(" | Title: ").append(item.getTitle());

        appendSpecificDetails(sb, item);

        System.out.println(sb.toString());
    }

    private void appendSpecificDetails(StringBuilder sb, Item item) {
        if (item instanceof Book book) {
            sb.append(" | Author: ").append(book.getAuthor());
        } else if (item instanceof Magazine mag) {
            sb.append(" | Author: ").append(mag.getAuthor());
        } else if (item instanceof AudioBook audio) {
            sb.append(" | Narrator: ").append(audio.getNarrator());
        } else if (item instanceof Ebook ebook) {
            sb.append(" | Size: ").append(ebook.getSizeInMB()).append(" MB");
        }
    }

    public String getHello() {
        return hello;
    }
}