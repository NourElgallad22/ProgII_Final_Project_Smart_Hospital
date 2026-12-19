package edu.alexu.smart_hospital.Queue;

import java.util.Comparator;

public class PriorityFirst implements QueueOrder, Comparator<QueueEntry> {//priority then arrival
    @Override
    public Comparator<QueueEntry> comparator() {
        return this;
    }

    @Override
    public int compare(QueueEntry a, QueueEntry b) {
        int rankA = a.getPriority().getRank();
        int rankB = b.getPriority().getRank();

        if (rankA > rankB) {
            return -1; // a before b
        }
        if (rankA < rankB) {
            return 1;  // b before a
        }

        // Same priority: earlier check-in comes first
        if (a.getCheckedInAt().isBefore(b.getCheckedInAt())) {
            return -1;
        }
        if (a.getCheckedInAt().isAfter(b.getCheckedInAt())) {
            return 1;
        }
        //same time; smaller token
        return a.getToken().compareTo(b.getToken());
    }
}