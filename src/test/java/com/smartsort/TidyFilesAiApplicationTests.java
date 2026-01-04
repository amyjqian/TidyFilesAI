package com.smartsort;

import com.smartsort.repository.FileHistoryRepository;
import com.smartsort.service.ClassifierService;
import com.smartsort.service.ContentExtractorService;
import com.smartsort.service.FileOrganizerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class TidyFilesAiApplicationTests {

    @Mock
    private ContentExtractorService contentExtractorService;

    @Mock
    private ClassifierService classifierService;

    @Mock
    private FileHistoryRepository fileHistoryRepository;

    private FileOrganizerService fileOrganizerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        fileOrganizerService = new FileOrganizerService(contentExtractorService, classifierService,
                fileHistoryRepository);
    }

    @Test
    void contextLoads() {
    }

    // Note: Testing actual file movement requires temporary files which is complex
    // for this basic setup.
    // We will verify the interaction flow here.

    @Test
    void testProcessFile_Flow() {
        // Set necessary properties that are normally injected by Spring
        org.springframework.test.util.ReflectionTestUtils.setField(fileOrganizerService, "targetDirectoryBase",
                "test-target-dir");

        File mockFile = mock(File.class);
        when(mockFile.exists()).thenReturn(true);
        when(mockFile.isDirectory()).thenReturn(false);
        when(mockFile.getName()).thenReturn("test_invoice.pdf");
        when(mockFile.toPath()).thenReturn(new File("test_invoice.pdf").toPath());

        when(contentExtractorService.extractContent(any())).thenReturn("Invoice content...");
        when(classifierService.classifyContent(any(), any())).thenReturn("Financial");

        // Execute the service method
        fileOrganizerService.processFile(mockFile);

        // Verify interactions
        verify(contentExtractorService).extractContent(mockFile);
        verify(classifierService).classifyContent(eq("test_invoice.pdf"), anyString());

        // Since the move likely fails (mock file setup), it should verify that history
        // is saved (success or specific failure)
        // or effectively that the flow completed through the try/catch block.
        verify(fileHistoryRepository).save(any());
    }

}
