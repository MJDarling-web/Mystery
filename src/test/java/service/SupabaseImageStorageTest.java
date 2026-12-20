package service;

import org.junit.jupiter.api.Test;

import javax.servlet.http.Part;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SupabaseImageStorageTest {

    @Test
    void rejectsContentThatIsNotAnImageBeforeRequiringStorageCredentials() {
        Part part = new MemoryPart(new byte[]{1, 2, 3});

        assertThrows(IllegalArgumentException.class,
                () -> new SupabaseImageStorage().upload(part));
    }

    @Test
    void rejectsFilesLargerThanTheUploadLimit() {
        Part part = new MemoryPart(new byte[0], SupabaseImageStorage.MAX_IMAGE_SIZE + 1);

        assertThrows(IllegalArgumentException.class,
                () -> new SupabaseImageStorage().upload(part));
    }

    private static final class MemoryPart implements Part {
        private final byte[] content;
        private final long size;

        private MemoryPart(byte[] content) {
            this(content, content.length);
        }

        private MemoryPart(byte[] content, long size) {
            this.content = content;
            this.size = size;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public String getContentType() {
            return "application/octet-stream";
        }

        @Override
        public String getName() {
            return "image";
        }

        @Override
        public String getSubmittedFileName() {
            return "image.bin";
        }

        @Override
        public long getSize() {
            return size;
        }

        @Override
        public void write(String fileName) {
        }

        @Override
        public void delete() {
        }

        @Override
        public String getHeader(String name) {
            return null;
        }

        @Override
        public Collection<String> getHeaders(String name) {
            return Collections.emptyList();
        }

        @Override
        public Collection<String> getHeaderNames() {
            return Collections.emptyList();
        }
    }
}
