package com.anass.taskmanager;

public final class TaskStoreTest {
    public static void main(String[] args) {
        TaskStore store = new TaskStore();
        Task created = store.create(new Task(0, "Tester", "Vérifier le CRUD", "TODO", "HIGH", "2027-03-15"));
        check(created.id() == 1, "Le premier identifiant doit valoir 1");
        check(store.findAll().size() == 1, "Une tâche doit être présente");
        check(store.update(1, new Task(0, "Tester", "Terminé", "DONE", "HIGH", "2027-03-15")).isPresent(),
                "La mise à jour doit réussir");
        check("DONE".equals(store.findById(1).orElseThrow().status()), "Le statut doit être DONE");
        check(store.delete(1), "La suppression doit réussir");
        check(store.findAll().isEmpty(), "Le magasin doit être vide");
        System.out.println("TaskStoreTest : OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
