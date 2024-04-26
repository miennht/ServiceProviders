package DAO;

import java.io.File;

import DAO.FileItem;
import DAO.User;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {
    private MutableLiveData<User> user          = new MutableLiveData<User>();
    private MutableLiveData<FileItem> fileItem  = new MutableLiveData<FileItem>();
    public SharedViewModel(){

    }

    public void setUser(User tmpUser){
        this.user.setValue(tmpUser);
    }
    public void setFileItem(FileItem file){
        this.fileItem.setValue(file);
    }
    public LiveData<User> getUser(){
        return user;
    }
    public LiveData<FileItem> getFileItem(){
        return fileItem;
    }

}
