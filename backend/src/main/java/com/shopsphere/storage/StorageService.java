package com.shopsphere.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction over image storage. The S3 implementation is the default; a
 * Cloudinary (or other) implementation can be swapped in without touching
 * callers.
 */
public interface StorageService {

    /**
     * Uploads the given file and returns its publicly accessible URL.
     *
     * @param file the multipart file to store (must not be empty)
     * @return the absolute URL of the stored object
     */
    String upload(MultipartFile file);
}
