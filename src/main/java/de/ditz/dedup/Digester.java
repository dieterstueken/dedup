package de.ditz.dedup;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinTask;

public class Digester {

    final DigestTree digestTree;

    int created = 0;
    int linked = 0;

    public Digester(DigestTree digestTree) {
        this.digestTree = digestTree;
    }

    private static Digester open(String digestRoot) throws IOException {
        return new Digester(DigestTree.root(digestRoot));
    }

    Task task(Path path) throws IOException {
        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);

        if(attrs.isSymbolicLink()) {
            return null;
        }

        if(attrs.isDirectory()) {
            return new DirectoryTask(path, attrs);
        }

        if(attrs.isRegularFile()) {
            return new FileTask(path, attrs);
        }

        return null;
    }

    abstract static class Task {

        final Path path;

        final BasicFileAttributes attrs;

        public Task(Path path, BasicFileAttributes attrs) {
            this.path = path;
            this.attrs = attrs;
        }

        abstract boolean run() throws IOException;
    }

    class DirectoryTask extends Task {

        public DirectoryTask(Path path, BasicFileAttributes attrs) {
            super(path, attrs);
        }

        boolean run() throws IOException {
            FileTime fileTime = attrs.lastModifiedTime();

            List<Task> tasks = new ArrayList<>();

            try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
                for (Path entry: stream) {
                    Task task = task(entry);
                    if(task!=null)
                        tasks.add(task);
                }
            }

            // this joins all file tasks
            for (Task task : tasks) {
                if(task instanceof FileTask)
                    task.run();
            }

            // verify modifications.
            // this runs all directory tasks, too.
            boolean modified = false;
            for (Task task : tasks) {
                modified |= task.run();
            }

            if(modified)
                Files.setLastModifiedTime(path, fileTime);

            return false;
        }
    }

    class FileTask extends Task {

        final ForkJoinTask<Boolean> task;

        public FileTask(Path path, BasicFileAttributes attrs) {
            super(path, attrs);

            task = ForkJoinTask.adapt(this::execute);
            task.fork();
        }

        boolean run() {
            return task.join();
        }

        boolean execute() throws IOException {
            MD5Digest digest = MD5Digest.digest(path);

            DigestFile file = digestTree.getFile(digest);

            DigestResult result = file.sync(path, attrs);

            if(result== DigestResult.replaced)
                ++linked;

            if(result== DigestResult.created)
                ++created;

            return result== DigestResult.replaced;
        }
    }

    public static void main(String[] args) throws IOException {
        if(args.length > 1) {
            Digester digester = Digester.open(args[0]);
            for(int i=1;i<args.length;i++) {
                digester.task(Paths.get(args[i])).run();
            }

            System.out.format("%,d created, %,d linked\n", digester.created, digester.linked);
        }
    }
}
