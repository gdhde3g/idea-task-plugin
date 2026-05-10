package com.fgz.taskmanager.ui;

import com.fgz.taskmanager.model.Task;
import com.fgz.taskmanager.model.TaskPriority;
import com.fgz.taskmanager.model.TaskUrgency;
import com.fgz.taskmanager.storage.TaskStorageService;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class TaskPanel extends JPanel {
    private final DefaultListModel<Task> listModel;
    private final JList<Task> taskList;
    private final JBTextField searchField;
    private final JButton addButton;
    private final JButton batchDeleteButton;
    private final JButton sortButton;
    private final JComboBox<TaskPriority> priorityFilter;
    private final JComboBox<TaskUrgency> urgencyFilter;
    private SortMode sortMode = SortMode.DEADLINE_ASC;
    private final Map<String, Boolean> expandedTasks = new HashMap<>();

    private enum SortMode {
        DEADLINE_ASC("截止日期(升序)"),
        DEADLINE_DESC("截止日期(降序)"),
        PRIORITY("优先级+紧急");

        private final String displayName;

        SortMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public TaskPanel() {
        setLayout(new BorderLayout());
        setBorder(JBUI.Borders.empty(8));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchField = new JBTextField();
        searchField.setToolTipText("搜索需求");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTasks(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTasks(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTasks(); }
        });

        addButton = new JButton("+ 新增");
        addButton.addActionListener(e -> showAddTaskDialog(null));
        addButton.setPreferredSize(new Dimension(80, 30));

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(addButton, BorderLayout.EAST);
        topPanel.add(searchRow);

        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        priorityFilter = new JComboBox<>(new TaskPriority[]{null, TaskPriority.HIGH, TaskPriority.MEDIUM, TaskPriority.LOW});
        priorityFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("全部优先级");
                } else if (value instanceof TaskPriority) {
                    setText(((TaskPriority) value).getValue());
                }
                return this;
            }
        });
        priorityFilter.addActionListener(e -> filterTasks());
        filterPanel.add(new JLabel("优先级:"));
        filterPanel.add(priorityFilter);

        urgencyFilter = new JComboBox<>(new TaskUrgency[]{null, TaskUrgency.URGENT, TaskUrgency.NORMAL, TaskUrgency.NOT_URGENT});
        urgencyFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("全部紧急程度");
                } else if (value instanceof TaskUrgency) {
                    setText(((TaskUrgency) value).getValue());
                }
                return this;
            }
        });
        urgencyFilter.addActionListener(e -> filterTasks());
        filterPanel.add(new JLabel("紧急程度:"));
        filterPanel.add(urgencyFilter);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        batchDeleteButton = new JButton("批量删除");
        batchDeleteButton.setEnabled(false);
        batchDeleteButton.addActionListener(e -> handleBatchDelete());

        sortButton = new JButton(sortMode.getDisplayName());
        sortButton.addActionListener(e -> toggleSort());
        actionPanel.add(batchDeleteButton);
        actionPanel.add(sortButton);

        filterRow.add(filterPanel, BorderLayout.WEST);
        filterRow.add(actionPanel, BorderLayout.EAST);
        topPanel.add(filterRow);

        add(topPanel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        taskList = new JList<>(listModel);
        taskList.setCellRenderer(new TaskCellRenderer());
        taskList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        taskList.setFixedCellHeight(-1);
        taskList.addListSelectionListener(e -> updateBatchDeleteButton());
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = taskList.locationToIndex(e.getPoint());
                if (index >= 0) {
                    Task task = listModel.getElementAt(index);
                    Rectangle cellBounds = taskList.getCellBounds(index, index);
                    if (cellBounds != null) {
                        int clickX = e.getX() - cellBounds.x;
                        int clickY = e.getY() - cellBounds.y;

                        if (clickX > cellBounds.width - 30 && clickY < 22) {
                            handleDelete(task);
                        } else if (clickX < 14 && clickY < 22) {
                            toggleExpand(task.getId());
                        } else if (e.getClickCount() == 2) {
                            showAddTaskDialog(task);
                        }
                    }
                }
            }
        });

        JBScrollPane scrollPane = new JBScrollPane(taskList);
        add(scrollPane, BorderLayout.CENTER);

        loadTasks();
    }

    private void toggleExpand(String taskId) {
        boolean expanded = expandedTasks.getOrDefault(taskId, false);
        expandedTasks.put(taskId, !expanded);
        taskList.repaint();
    }

    private void updateBatchDeleteButton() {
        batchDeleteButton.setEnabled(taskList.getSelectedIndices().length > 0);
    }

    private void loadTasks() {
        listModel.clear();
        List<Task> tasks = TaskStorageService.getInstance().getStorage().getAllTasks();
        List<Task> sortedTasks = sortTasks(tasks);
        for (Task task : sortedTasks) {
            listModel.addElement(task);
        }
    }

    private List<Task> sortTasks(List<Task> tasks) {
        switch (sortMode) {
            case DEADLINE_ASC:
                return tasks.stream()
                        .sorted((t1, t2) -> {
                            if (t1.isOverdue() && !t2.isOverdue()) return -1;
                            if (!t1.isOverdue() && t2.isOverdue()) return 1;
                            if (t1.getDeadline() == null && t2.getDeadline() == null) return 0;
                            if (t1.getDeadline() == null) return 1;
                            if (t2.getDeadline() == null) return -1;
                            return t1.getDeadline().compareTo(t2.getDeadline());
                        })
                        .collect(Collectors.toList());
            case DEADLINE_DESC:
                return tasks.stream()
                        .sorted((t1, t2) -> {
                            if (t1.isOverdue() && !t2.isOverdue()) return -1;
                            if (!t1.isOverdue() && t2.isOverdue()) return 1;
                            if (t1.getDeadline() == null && t2.getDeadline() == null) return 0;
                            if (t1.getDeadline() == null) return -1;
                            if (t2.getDeadline() == null) return 1;
                            return t2.getDeadline().compareTo(t1.getDeadline());
                        })
                        .collect(Collectors.toList());
            case PRIORITY:
            default:
                return tasks.stream()
                        .sorted((t1, t2) -> {
                            int priorityCompare = t2.getPriority().ordinal() - t1.getPriority().ordinal();
                            if (priorityCompare != 0) return priorityCompare;
                            return t2.getUrgency().ordinal() - t1.getUrgency().ordinal();
                        })
                        .collect(Collectors.toList());
        }
    }

    private void filterTasks() {
        String keyword = searchField.getText().toLowerCase().trim();
        TaskPriority selectedPriority = (TaskPriority) priorityFilter.getSelectedItem();
        TaskUrgency selectedUrgency = (TaskUrgency) urgencyFilter.getSelectedItem();

        listModel.clear();
        List<Task> tasks = TaskStorageService.getInstance().getStorage().getAllTasks();
        List<Task> filteredTasks = tasks.stream()
                .filter(t -> {
                    if (!keyword.isEmpty()) {
                        if (!t.getName().toLowerCase().contains(keyword) &&
                                !(t.getDescription() != null && t.getDescription().toLowerCase().contains(keyword))) {
                            return false;
                        }
                    }
                    if (selectedPriority != null && t.getPriority() != selectedPriority) {
                        return false;
                    }
                    if (selectedUrgency != null && t.getUrgency() != selectedUrgency) {
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
        List<Task> sortedTasks = sortTasks(filteredTasks);
        for (Task task : sortedTasks) {
            listModel.addElement(task);
        }
    }

    private void toggleSort() {
        switch (sortMode) {
            case DEADLINE_ASC:
                sortMode = SortMode.DEADLINE_DESC;
                break;
            case DEADLINE_DESC:
                sortMode = SortMode.PRIORITY;
                break;
            case PRIORITY:
            default:
                sortMode = SortMode.DEADLINE_ASC;
                break;
        }
        sortButton.setText(sortMode.getDisplayName());
        loadTasks();
    }

    private void showAddTaskDialog(Task task) {
        TaskDialog dialog = new TaskDialog(getTopLevelAncestor() instanceof Frame ? (Frame) getTopLevelAncestor() : null, task);
        dialog.setVisible(true);
        if (dialog.isOK()) {
            Task newTask = dialog.getTask();
            if (task == null) {
                TaskStorageService.getInstance().getStorage().addTask(newTask);
            } else {
                TaskStorageService.getInstance().getStorage().updateTask(newTask);
            }
            loadTasks();
        }
    }

    private void handleDelete(Task task) {
        int result = JOptionPane.showConfirmDialog(this, "确定删除?", "确认", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            TaskStorageService.getInstance().getStorage().deleteTask(task.getId());
            expandedTasks.remove(task.getId());
            loadTasks();
        }
    }

    private void handleBatchDelete() {
        int[] selectedIndices = taskList.getSelectedIndices();
        if (selectedIndices.length == 0) return;

        int result = JOptionPane.showConfirmDialog(this, "删除选中的 " + selectedIndices.length + " 个?", "确认", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            List<String> taskIds = new ArrayList<>();
            for (int index : selectedIndices) {
                taskIds.add(listModel.getElementAt(index).getId());
                expandedTasks.remove(listModel.getElementAt(index).getId());
            }
            TaskStorageService.getInstance().getStorage().deleteTasks(taskIds);
            loadTasks();
        }
    }

    public void refresh() {
        loadTasks();
    }

    private class TaskCellRenderer extends DefaultListCellRenderer {
        private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        private final Border selectedBorder = BorderFactory.createLineBorder(new Color(66, 133, 244), 1);
        private final Border normalBorder = BorderFactory.createLineBorder(new Color(230, 230, 230), 1);

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            if (value instanceof Task) {
                Task task = (Task) value;
                boolean expanded = expandedTasks.getOrDefault(task.getId(), false);

                JPanel panel = new JPanel();
                panel.setLayout(new BorderLayout(4, 3));
                panel.setBorder(isSelected ? selectedBorder : normalBorder);
                panel.setBackground(isSelected ? new Color(245, 248, 255) : Color.WHITE);
                panel.setOpaque(true);
                panel.setPreferredSize(new Dimension(list.getWidth(), expanded ? 100 : 48));

                JPanel header = new JPanel(new BorderLayout(4, 0));

                JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
                JLabel expandIcon = new JLabel(expanded ? "▼" : "▶");
                expandIcon.setFont(new Font("Monospaced", Font.PLAIN, 10));
                expandIcon.setForeground(Color.GRAY);
                left.add(expandIcon);

                JLabel name = new JLabel(task.getName());
                name.setFont(new Font("SansSerif", Font.BOLD, 13));
                name.setForeground(new Color(33, 33, 33));
                left.add(name);

                if (task.isOverdue()) {
                    JLabel overdue = new JLabel("已逾期");
                    overdue.setFont(new Font("SansSerif", Font.PLAIN, 10));
                    overdue.setForeground(Color.WHITE);
                    overdue.setBackground(new Color(220, 53, 69));
                    overdue.setOpaque(true);
                    overdue.setBorder(BorderFactory.createEmptyBorder(1, 6, 1, 6));
                    left.add(overdue);
                }

                header.add(left, BorderLayout.WEST);

                JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));

                JLabel priority = new JLabel(getPriorityText(task.getPriority()));
                priority.setFont(new Font("SansSerif", Font.PLAIN, 11));
                priority.setForeground(getPriorityTextColor(task.getPriority()));
                right.add(priority);

                JLabel urgency = new JLabel(getUrgencyText(task.getUrgency()));
                urgency.setFont(new Font("SansSerif", Font.PLAIN, 11));
                urgency.setForeground(getUrgencyTextColor(task.getUrgency()));
                right.add(urgency);

                JLabel delete = new JLabel("×");
                delete.setFont(new Font("SansSerif", Font.BOLD, 14));
                delete.setForeground(new Color(220, 53, 69));
                delete.setPreferredSize(new Dimension(20, 20));
                delete.setHorizontalAlignment(SwingConstants.CENTER);
                right.add(delete);

                header.add(right, BorderLayout.EAST);
                panel.add(header, BorderLayout.NORTH);

                JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
                if (task.getDeadline() != null) {
                    JLabel deadline = new JLabel("截止: " + task.getDeadline().format(dateFormatter));
                    deadline.setFont(new Font("SansSerif", Font.PLAIN, 11));
                    if (task.isOverdue()) {
                        deadline.setForeground(new Color(220, 53, 69));
                    } else if (task.isNearDeadline()) {
                        deadline.setForeground(new Color(255, 152, 0));
                    } else {
                        deadline.setForeground(new Color(100, 100, 100));
                    }
                    info.add(deadline);
                } else {
                    JLabel noDeadline = new JLabel("无截止日期");
                    noDeadline.setFont(new Font("SansSerif", Font.PLAIN, 11));
                    noDeadline.setForeground(new Color(150, 150, 150));
                    info.add(noDeadline);
                }
                panel.add(info, BorderLayout.CENTER);

                if (expanded && task.getDescription() != null && !task.getDescription().isEmpty()) {
                    JPanel descPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 2));
                    JLabel descLabel = new JLabel();
                    String descText = "<html><font size='2'>描述: " + task.getDescription().replace("\n", "<br>") + "</font></html>";
                    descLabel.setText(descText);
                    descLabel.setForeground(new Color(80, 80, 80));
                    descPanel.add(descLabel);
                    panel.add(descPanel, BorderLayout.SOUTH);
                }

                return panel;
            }
            return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        }

        private String getPriorityText(TaskPriority p) {
            switch (p) {
                case HIGH: return "[高]";
                case MEDIUM: return "[中]";
                case LOW: return "[低]";
                default: return "[?]";
            }
        }

        private Color getPriorityTextColor(TaskPriority p) {
            switch (p) {
                case HIGH: return new Color(220, 53, 69);
                case MEDIUM: return new Color(41, 128, 185);
                case LOW: return new Color(108, 117, 125);
                default: return Color.GRAY;
            }
        }

        private String getUrgencyText(TaskUrgency u) {
            switch (u) {
                case URGENT: return "[紧急]";
                case NORMAL: return "[一般]";
                case NOT_URGENT: return "[不紧急]";
                default: return "[?]";
            }
        }

        private Color getUrgencyTextColor(TaskUrgency u) {
            switch (u) {
                case URGENT: return new Color(255, 152, 0);
                case NORMAL: return new Color(80, 80, 80);
                case NOT_URGENT: return new Color(46, 125, 50);
                default: return Color.GRAY;
            }
        }
    }
}
