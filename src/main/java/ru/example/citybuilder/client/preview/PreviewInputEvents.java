package ru.example.citybuilder.client.preview;

/**
 * Обработка клавиш предпросмотра временно отключена вместе с 3D-отрисовкой.
 * В Forge 26.2 события ввода не отменяются старым setCanceled API.
 */
public final class PreviewInputEvents {
    private PreviewInputEvents() {
    }
}
