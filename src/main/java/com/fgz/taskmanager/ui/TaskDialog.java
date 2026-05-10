package com.fgz.taskmanager.ui;

import com.fgz.taskmanager.model.Task;
import com.fgz.taskmanager.model.TaskPriority;
import com.fgz.taskmanager.model.TaskUrgency;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class TaskDialog extends JDialog {
    private final JTextField nameField;
    private final JTextArea descriptionArea;
    private final JComboBox<TaskPriority> priorityComboBox;
    private final JComboBox<TaskUrgency> urgencyComboBox;
    private final JSpinner deadlineSpinner;
    private final JCheckBox setDeadlineCheckbox;
    private Task task;
    private boolean ok = false;

    public TaskDialog(Frame parent, @Nullable Task task) {
        super(parent, task == null ? "新增需求" : "编辑需求", true);
        this.task = task;
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        nameField = new JTextField(25);

        descriptionArea = new JTextArea(4, 25);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(350, 80));

        priorityComboBox = new JComboBox<>(TaskPriority.values());
        priorityComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TaskPriority) {
                    setText(((TaskPriority) value).getDisplayName());
                }
                return this;
            }
        });

        urgencyComboBox = new JComboBox<>(TaskUrgency.values());
        urgencyComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TaskUrgency) {
                    setText(((TaskUrgency) value).getDisplayName());
                }
                return this;
            }
        });

        deadlineSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(deadlineSpinner, "yyyy-MM-dd");
        deadlineSpinner.setEditor(dateEditor);
        deadlineSpinner.setValue(new Date());
        deadlineSpinner.setEnabled(false);

        setDeadlineCheckbox = new JCheckBox("设置截止日期");
        setDeadlineCheckbox.addActionListener(e -> deadlineSpinner.setEnabled(setDeadlineCheckbox.isSelected()));

        if (task != null) {
            nameField.setText(task.getName());
            descriptionArea.setText(task.getDescription() != null ? task.getDescription() : "");
            priorityComboBox.setSelectedItem(task.getPriority());
            urgencyComboBox.setSelectedItem(task.getUrgency());
            if (task.getDeadline() != null) {
                setDeadlineCheckbox.setSelected(true);
                deadlineSpinner.setEnabled(true);
                deadlineSpinner.setValue(Date.from(task.getDeadline().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }
        }

        contentPanel.add(createLabeledField("需求名称 (必填)", nameField));
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(createLabeledComponent("需求描述", descScrollPane));
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(createLabeledField("优先级 (必填)", priorityComboBox));
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(createLabeledField("紧急程度 (必填)", urgencyComboBox));
        contentPanel.add(Box.createVerticalStrut(8));

        JPanel deadlinePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        deadlinePanel.add(setDeadlineCheckbox);
        deadlinePanel.add(deadlineSpinner);
        contentPanel.add(deadlinePanel);

        add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton okButton = new JButton("确认");
        okButton.addActionListener(e -> {
            if (validateInput()) {
                ok = true;
                dispose();
            }
        });

        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createLabeledField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.add(new JLabel(label), BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createLabeledComponent(String label, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private boolean validateInput() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入需求名称", "提示", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (name.length() > 50) {
            JOptionPane.showMessageDialog(this, "需求名称不能超过50个字符", "提示", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    public boolean isOK() {
        return ok;
    }

    public Task getTask() {
        if (task == null) {
            task = new Task();
        }
        task.setName(nameField.getText().trim());
        task.setDescription(descriptionArea.getText().trim());
        task.setPriority((TaskPriority) priorityComboBox.getSelectedItem());
        task.setUrgency((TaskUrgency) urgencyComboBox.getSelectedItem());

        if (setDeadlineCheckbox.isSelected()) {
            Date date = (Date) deadlineSpinner.getValue();
            task.setDeadline(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        } else {
            task.setDeadline(null);
        }

        return task;
    }
}