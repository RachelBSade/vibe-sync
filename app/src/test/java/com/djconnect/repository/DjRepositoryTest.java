package com.djconnect.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.djconnect.data.local.DjDao;
import com.djconnect.data.local.DjEntity;
import com.djconnect.model.Dj;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class DjRepositoryTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private FirebaseFirestore db;
    @Mock
    private CollectionReference djsRef;
    @Mock
    private CollectionReference clubsRef;
    @Mock
    private DjDao djDao;
    @Mock
    private ExecutorService executorService;
    @Mock
    private Task<QuerySnapshot> queryTask;
    @Mock
    private QuerySnapshot querySnapshot;

    private DjRepository repository;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(db.collection("djs")).thenReturn(djsRef);
        when(db.collection("clubs")).thenReturn(clubsRef);
        when(djDao.getAllDjs()).thenReturn(new MutableLiveData<>(new ArrayList<>()));
        
        repository = new DjRepository(db, djDao, executorService);
    }

    @Test
    public void getAllDjs_SuccessfulMapping() {
        // Setup mock documents
        QueryDocumentSnapshot document = mock(QueryDocumentSnapshot.class);
        Dj mockDj = new Dj();
        mockDj.setDjId("123");
        mockDj.setName("Test DJ");
        when(document.toObject(Dj.class)).thenReturn(mockDj);
        
        List<QueryDocumentSnapshot> documents = Collections.singletonList(document);
        when(querySnapshot.iterator()).thenReturn(documents.iterator());
        when(queryTask.isSuccessful()).thenReturn(true);
        when(queryTask.getResult()).thenReturn(querySnapshot);
        when(djsRef.get()).thenReturn(queryTask);

        // Call method
        repository.getAllDjs();

        // Verify task listener was added
        ArgumentCaptor<OnCompleteListener<QuerySnapshot>> captor = ArgumentCaptor.forClass(OnCompleteListener.class);
        verify(queryTask).addOnCompleteListener(captor.capture());

        // Trigger listener
        captor.getValue().onComplete(queryTask);

        // Verify conversion (indirectly by checking if it tried to insert into DAO)
        verify(executorService).execute(any(Runnable.class));
    }

    @Test
    public void getAllDjs_EmptyResult() {
        when(querySnapshot.iterator()).thenReturn(Collections.emptyIterator());
        when(queryTask.isSuccessful()).thenReturn(true);
        when(queryTask.getResult()).thenReturn(querySnapshot);
        when(djsRef.get()).thenReturn(queryTask);

        repository.getAllDjs();

        ArgumentCaptor<OnCompleteListener<QuerySnapshot>> captor = ArgumentCaptor.forClass(OnCompleteListener.class);
        verify(queryTask).addOnCompleteListener(captor.capture());
        captor.getValue().onComplete(queryTask);

        // Should still execute to delete/insert empty list
        verify(executorService).execute(any(Runnable.class));
    }
}
