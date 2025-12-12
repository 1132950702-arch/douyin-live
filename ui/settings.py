from PyQt6.QtWidgets import (
    QDialog, QVBoxLayout, QHBoxLayout, QLabel, QLineEdit, 
    QPushButton, QListWidget, QFileDialog, QSpinBox, QColorDialog, QFormLayout
)
from PyQt6.QtCore import Qt
from utils.config import config

class SettingsDialog(QDialog):
    def __init__(self, parent=None):
        super().__init__(parent)
        self.setWindowTitle("抖音点赞互动 - 设置")
        self.resize(500, 600)
        self.init_ui()

    def init_ui(self):
        layout = QVBoxLayout(self)

        # Form Layout
        form = QFormLayout()

        # URL
        self.url_input = QLineEdit(config.get("live_url"))
        form.addRow("直播间链接:", self.url_input)

        # Window Size
        size_layout = QHBoxLayout()
        self.w_input = QSpinBox()
        self.w_input.setRange(100, 3840)
        self.w_input.setValue(config.get("window_width"))
        self.h_input = QSpinBox()
        self.h_input.setRange(100, 2160)
        self.h_input.setValue(config.get("window_height"))
        size_layout.addWidget(QLabel("宽:"))
        size_layout.addWidget(self.w_input)
        size_layout.addWidget(QLabel("高:"))
        size_layout.addWidget(self.h_input)
        form.addRow("窗口大小:", size_layout)

        # Icon Input
        icon_layout = QHBoxLayout()
        self.icon_input = QLineEdit(config.get("icon_path"))
        browse_btn = QPushButton("浏览...")
        browse_btn.clicked.connect(self.browse_icon)
        icon_layout.addWidget(self.icon_input)
        icon_layout.addWidget(browse_btn)
        form.addRow("自定义图标:", icon_layout)

        # Font Size
        self.font_input = QSpinBox()
        self.font_input.setValue(config.get("font_size"))
        form.addRow("字体大小:", self.font_input)

        layout.addLayout(form)

        # Thank Messages
        layout.addWidget(QLabel("感谢语列表 (一行一个):"))
        self.msg_list = QListWidget()
        self.msg_list.addItems(config.get("thank_messages"))
        layout.addWidget(self.msg_list)

        btn_layout = QHBoxLayout()
        add_btn = QPushButton("添加")
        add_btn.clicked.connect(self.add_msg)
        del_btn = QPushButton("删除")
        del_btn.clicked.connect(self.del_msg)
        btn_layout.addWidget(add_btn)
        btn_layout.addWidget(del_btn)
        layout.addLayout(btn_layout)
        
        # Helper text field for adding
        self.new_msg_curr = QLineEdit()
        self.new_msg_curr.setPlaceholderText("输入新感谢语...")
        layout.addWidget(self.new_msg_curr)


        # Buttons
        action_layout = QHBoxLayout()
        save_btn = QPushButton("保存")
        save_btn.clicked.connect(self.save_config)
        cancel_btn = QPushButton("取消")
        cancel_btn.clicked.connect(self.reject)
        
        action_layout.addWidget(save_btn)
        action_layout.addWidget(cancel_btn)
        layout.addLayout(action_layout)

    def browse_icon(self):
        f, _ = QFileDialog.getOpenFileName(self, "选择图标", "", "Images (*.png *.jpg *.ico)")
        if f:
            self.icon_input.setText(f)

    def add_msg(self):
        text = self.new_msg_curr.text().strip()
        if text:
            self.msg_list.addItem(text)
            self.new_msg_curr.clear()

    def del_msg(self):
        row = self.msg_list.currentRow()
        if row >= 0:
            self.msg_list.takeItem(row)

    def save_config(self):
        config.set("live_url", self.url_input.text())
        config.set("window_width", self.w_input.value())
        config.set("window_height", self.h_input.value())
        config.set("icon_path", self.icon_input.text())
        config.set("font_size", self.font_input.value())
        
        msgs = []
        for i in range(self.msg_list.count()):
            msgs.append(self.msg_list.item(i).text())
        config.set("thank_messages", msgs)
        
        self.accept()
