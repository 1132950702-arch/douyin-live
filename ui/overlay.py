import random
from PyQt6.QtWidgets import QWidget, QLabel, QVBoxLayout, QApplication
from PyQt6.QtCore import Qt, QTimer, QPropertyAnimation, QEasingCurve, QPoint, QRect, pyqtProperty
from PyQt6.QtGui import QPainter, QColor, QFont, QBrush, QPen, QImage, QPixmap
from utils.config import config

class BubbleLabel(QLabel):
    def __init__(self, text, icon_path, parent=None):
        super().__init__(parent)
        self.text_content = text
        self.icon_path = icon_path
        self._font_size = config.get("font_size")  # Use config
        self._color = config.get("text_color")
        
        self.setFont(QFont("Microsoft YaHei", self._font_size, QFont.Weight.Bold))
        self.adjustSize()
        # Initial position will be set by the layout or manually
        
        # Load Icon
        self.pixmap = None
        if icon_path:
            try:
                img = QImage(icon_path)
                if not img.isNull():
                    self.pixmap = QPixmap.fromImage(img.scaled(
                        40, 40, Qt.AspectRatioMode.KeepAspectRatio, Qt.TransformationMode.SmoothTransformation
                    ))
            except Exception:
                pass
                
        # Calculate size
        self.padding_x = 20
        self.padding_y = 10
        width = self.fontMetrics().horizontalAdvance(self.text_content) + self.padding_x * 2
        if self.pixmap:
            width += 50 # Space for icon
        height = self.fontMetrics().height() + self.padding_y * 2
        self.resize(width, height)
        
        # Opacity property for animation
        self._opacity = 1.0

    @pyqtProperty(float)
    def opacity(self):
        return self._opacity

    @opacity.setter
    def opacity(self, val):
        self._opacity = val
        self.update()

    def paintEvent(self, event):
        painter = QPainter(self)
        painter.setRenderHint(QPainter.RenderHint.Antialiasing)
        
        # Draw background (Semi-transparent gradient or solid)
        # Random pastel color background
        colors = [
            QColor(255, 183, 178, 200), # Pastel Red
            QColor(255, 228, 225, 200), # Misty Rose
            QColor(226, 240, 203, 200), # Dirty White
            QColor(255, 218, 193, 200), # Peach
            QColor(181, 234, 215, 200), # Magic Mint
            QColor(199, 206, 234, 200)  # Periwinkle
        ]
        bg_color = random.choice(colors)
        bg_color.setAlphaF(self._opacity * 0.8) # Combined opacity
        
        painter.setBrush(QBrush(bg_color))
        painter.setPen(Qt.PenStyle.NoPen)
        rect = self.rect()
        painter.drawRoundedRect(rect, 20, 20) # Rounded corners
        
        # Draw Icon
        text_x = self.padding_x
        if self.pixmap:
            icon_y = (rect.height() - 40) // 2
            painter.setOpacity(self._opacity)
            painter.drawPixmap(self.padding_x, icon_y, self.pixmap)
            text_x += 50
            
        # Draw Text
        painter.setPen(QColor(self._color))
        painter.setOpacity(self._opacity)
        font = self.font()
        painter.setFont(font)
        
        # Vertically align text
        text_rect = QRect(text_x, 0, rect.width() - text_x - self.padding_x, rect.height())
        painter.drawText(text_rect, Qt.AlignmentFlag.AlignVCenter | Qt.AlignmentFlag.AlignLeft, self.text_content)


class OverlayWindow(QWidget):
    def __init__(self):
        super().__init__()
        
        # Window Flags for transparency and overlay
        self.setWindowFlags(
            Qt.WindowType.FramelessWindowHint | 
            Qt.WindowType.WindowStaysOnTopHint | 
            Qt.WindowType.Tool  # Tool window often hides from taskbar, but we might want it visible?
        )
        self.setAttribute(Qt.WidgetAttribute.WA_TranslucentBackground)
        self.setAttribute(Qt.WidgetAttribute.WA_TransparentForMouseEvents, True) # Click through!
        
        # Size
        w = config.get("window_width")
        h = config.get("window_height")
        self.resize(w, h)
        
        # Manage bubbles
        self.bubbles = []
        
        # Timer to clean up finished animations
        self.cleanup_timer = QTimer(self)
        self.cleanup_timer.timeout.connect(self.cleanup_bubbles)
        self.cleanup_timer.start(1000)

    def add_message(self, nickname, count, thank_msg):
        # Generate text
        if not thank_msg:
             messages = config.get("thank_messages")
             thank_msg = random.choice(messages) if messages else "Thank you!"
             
        full_text = f"{nickname} {thank_msg}"
        if count > 1:
            full_text += f" x{count}"
            
        icon_path = config.get("icon_path")
        
        bubble = BubbleLabel(full_text, icon_path, self)
        bubble.show()
        
        # Determine track/position
        # Simple vertical scrolling: Start from bottom, move up
        start_x = 20 # Padding left
        # Find a vertical slot or just stack? 
        # Let's try "Bubbling up from random x" or "Fixed tracks"
        # User wants "Vertical scrolling danmaku"
        
        # Let's pick a random X to make it look like comments
        # start_x = random.randint(10, self.width() - bubble.width() - 10)
        # Actually user wants 'Fixed tracks' usually for legibility, but let's do simple stack from bottom
        
        # Animation
        start_y = self.height()
        end_y = -bubble.height() # Move off screen
        duration = random.randint(4000, 6000) # 4-6 seconds scroll
        
        anim = QPropertyAnimation(bubble, b"pos", self)
        anim.setStartValue(QPoint(start_x, start_y))
        anim.setEndValue(QPoint(start_x, end_y))
        anim.setDuration(duration)
        anim.setEasingCurve(QEasingCurve.Type.Linear)
        
        # Fade out near end?
        # Maybe parallel animation group for opacity? For now just simple scroll
        
        anim.finished.connect(lambda: self.remove_bubble(bubble))
        anim.start()
        
        # Store ref
        bubble.anim = anim
        self.bubbles.append(bubble)

    def remove_bubble(self, bubble):
        if bubble in self.bubbles:
            bubble.setParent(None)
            bubble.deleteLater()
            self.bubbles.remove(bubble)

    def cleanup_bubbles(self):
        # Additional safety cleanup
        pass
        
    def paintEvent(self, event):
        # Just to confirm area in dev mode (optional)
        # painter = QPainter(self)
        # painter.fillRect(self.rect(), QColor(0, 0, 0, 10)) # Slight tint to see window exists
        pass
    
    def update_config(self):
        w = config.get("window_width")
        h = config.get("window_height")
        self.resize(w, h)
