package ru.example.citybuilder.client.preview;

/**
 * Точка подключения клиентского предпросмотра.
 *
 * В Minecraft 26.2 старый рендер через RenderType и RenderLevelStageEvent
 * отсутствует. 3D-отрисовка намеренно отключена до переноса на новый
 * extraction/render pipeline, чтобы клиентский код компилировался против 26.2.
 * Управление состоянием предпросмотра остаётся в PlacementPreview.
 */
public final class PreviewRenderEvents {
    private PreviewRenderEvents() {
    }
}
