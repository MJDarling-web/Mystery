package web;

import service.SupabaseImageStorage;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;
import java.io.IOException;

final class ImageUploadSupport {
    private ImageUploadSupport() {
    }

    static String resolveImageUrl(HttpServletRequest request, String urlParameter)
            throws IOException, ServletException {
        return resolveImageUrl(request, urlParameter, "imageFile", "cameraImageFile");
    }

    static String resolveImageUrl(HttpServletRequest request, String urlParameter,
                                  String uploadField, String cameraField)
            throws IOException, ServletException {
        return resolveImageUrl(request, urlParameter, uploadField, cameraField, 0);
    }

    static String resolveImageUrl(HttpServletRequest request, String urlParameter,
                                  String uploadField, String cameraField, int urlIndex)
            throws IOException, ServletException {
        String[] urls = request.getParameterValues(urlParameter);
        String url = urls != null && urlIndex < urls.length ? trimToNull(urls[urlIndex]) : null;
        Part upload = request.getPart(uploadField);
        Part camera = request.getPart(cameraField);
        boolean hasUpload = upload != null && upload.getSize() > 0;
        boolean hasCamera = camera != null && camera.getSize() > 0;
        if (hasUpload && hasCamera) {
            throw new IllegalArgumentException("Choose either an existing photo or a camera photo, not both.");
        }
        if ((hasUpload || hasCamera) && url != null) {
            throw new IllegalArgumentException("Use either an image URL or an uploaded photo, not both.");
        }
        Part image = hasUpload ? upload : (hasCamera ? camera : null);
        return image == null ? url : new SupabaseImageStorage().upload(image);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
