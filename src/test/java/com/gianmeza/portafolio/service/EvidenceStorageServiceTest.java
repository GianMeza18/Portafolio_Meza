package com.gianmeza.portafolio.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class EvidenceStorageServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private EvidenceStorageService storage;

    @Test
    void savesZipWithArchiveTypeAndMimeType() throws Exception {
        MockMultipartFile file = new MockMultipartFile("files", "project.zip", "application/zip", new byte[] {1});

        var saved = storage.saveFile(3, file);

        assertEquals("ZIP", saved.type());
        assertEquals("bi-file-earmark-zip", saved.icon());
        ArgumentCaptor<Object[]> values = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate).update(contains("INSERT INTO trabajos"), values.capture());
        assertEquals("application/zip", values.getValue()[2]);
    }

    @Test
    void savesApkWithApplicationTypeAndMimeType() throws Exception {
        MockMultipartFile file = new MockMultipartFile("files", "app.apk", "application/octet-stream", new byte[] {1});

        var saved = storage.saveFile(3, file);

        assertEquals("APK", saved.type());
        assertEquals("bi-android", saved.icon());
        ArgumentCaptor<Object[]> values = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate).update(contains("INSERT INTO trabajos"), values.capture());
        assertEquals("application/vnd.android.package-archive", values.getValue()[2]);
    }

    @Test
    void rejectsUnsupportedFilesBeforeSavingAnyFiles() {
        MockMultipartFile file = new MockMultipartFile("files", "script.jsp", "text/html", new byte[] {1});

        assertThrows(IllegalArgumentException.class, () -> storage.saveFiles(3, new MockMultipartFile[] {file}));

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void addsFilesWithoutDeletingExistingWorks() throws Exception {
        MockMultipartFile file = new MockMultipartFile("files", "new-work.zip", "application/zip", new byte[] {1});

        storage.saveFiles(3, new MockMultipartFile[] {file});

        ArgumentCaptor<Object[]> values = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate).update(contains("INSERT INTO trabajos"), values.capture());
        assertEquals("new-work.zip", values.getValue()[1]);
        verifyNoMoreInteractions(jdbcTemplate);
    }
}
