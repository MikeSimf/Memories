package ru.dndmemory.domain.extender;

import javax.persistence.Column;
import java.util.UUID;

/** Объект с картинкой: ссылка на загруженный файл. */
public interface ImageExtender {

    /** Файлы объекта в JSON: фото галереи, карты, документы. */
    @Column(columnDefinition = "jsonb")
    String getFiles();

    void setFiles(String files);

    @Column(name = "image_file_id")
    UUID getImageFileId();

    void setImageFileId(UUID imageFileId);

    /** Аватар объекта: отдельная картинка, не из галереи. */
    @Column(name = "avatar_file_id")
    UUID getAvatarFileId();

    void setAvatarFileId(UUID avatarFileId);
}
