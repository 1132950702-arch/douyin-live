import sys
from PyQt6.QtWidgets import QApplication, QSystemTrayIcon, QMenu
from PyQt6.QtGui import QIcon, QAction
from PyQt6.QtCore import QTimer
from ui.overlay import OverlayWindow
from ui.settings import SettingsDialog
from service.live_service import MockLiveService # Replace with real later
from utils.config import config
import os

class MainApp:
    def __init__(self):
        self.app = QApplication(sys.argv)
        self.app.setQuitOnLastWindowClosed(False)
        
        # Create Overlay
        self.overlay = OverlayWindow()
        self.overlay.show()
        
        # Service
        self.service = MockLiveService()
        self.service.on_like.connect(self.overlay.add_message)
        self.service.start(config.get("live_url"))
        
        # System Tray
        self.setup_tray()
        
        # Show Settings on first run if config looks empty?
        # self.show_settings()

    def setup_tray(self):
        self.tray_icon = QSystemTrayIcon(self.app)
        
        # Default icon or config icon
        icon_path = config.get("icon_path")
        if icon_path and os.path.exists(icon_path):
            self.tray_icon.setIcon(QIcon(icon_path))
        else:
            # Create a simple colored icon if none exists
            # For now use a standard system icon or text?
            # PyQt doesn't have standard built-in icons easily accessibly by enum for Tray
            # We'll rely on text or a fallback local asset
            pass 
        
        # Menu
        menu = QMenu()
        
        setting_action = QAction("设置 (Settings)", self.app)
        setting_action.triggered.connect(self.show_settings)
        menu.addAction(setting_action)
        
        test_action = QAction("测试点赞 (Test)", self.app)
        test_action.triggered.connect(self.simulate_like)
        menu.addAction(test_action)
        
        quit_action = QAction("退出 (Quit)", self.app)
        quit_action.triggered.connect(self.quit_app)
        menu.addAction(quit_action)
        
        self.tray_icon.setContextMenu(menu)
        self.tray_icon.setToolTip("抖音点赞感谢")
        self.tray_icon.show()

    def show_settings(self):
        dlg = SettingsDialog()
        if dlg.exec():
            # Config updated
            self.overlay.update_config()
            # Restart service if URL changed?
            # self.service.stop()
            # self.service.start(config.get("live_url"))

    def simulate_like(self):
        self.overlay.add_message("TestUser", 1, "Testing!")

    def quit_app(self):
        self.service.stop()
        self.app.quit()

    def run(self):
        sys.exit(self.app.exec())

if __name__ == "__main__":
    main = MainApp()
    main.run()
