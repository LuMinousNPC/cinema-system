package com.LuMinous.cinema.sys.ui;

import com.LuMinous.cinema.sys.entity.*;
import com.LuMinous.cinema.sys.starter.CinemaClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Date;

public class MainFrame extends JFrame {

    private final JTabbedPane tabbedPane;
    private final User currentUser;

    public MainFrame() {
        currentUser = CinemaClient.getCurrentUser();
        setTitle("影院选票系统 - " + currentUser.getUsername() + " [" +
                (currentUser.isManager() ? "管理员" : "普通用户") + "]");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel welcomeLabel = new JLabel("欢迎，" + currentUser.getUsername());
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        topBar.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(MainFrame.this, "确定退出登录？", "确认", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                CinemaClient.setCurrentUser(null);
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(logoutBtn);
        topBar.add(btnPanel, BorderLayout.EAST);

        tabbedPane = new JTabbedPane();

        if (currentUser.isManager()) {
            tabbedPane.addTab("影片管理", new FilmManagementPanel());
            tabbedPane.addTab("影厅管理", new FilmHallManagementPanel());
            tabbedPane.addTab("播放计划管理", new FilmPlanManagementPanel());
            tabbedPane.addTab("用户管理", new UserManagementPanel());
            tabbedPane.addTab("订单管理", new AdminOrderPanel());
        } else {
            tabbedPane.addTab("购买影票", new BuyTicketPanel());
            tabbedPane.addTab("我的订单", new UserOrderPanel());
        }

        add(topBar, BorderLayout.NORTH);
        add(tabbedPane);
    }

    // ========== 影片管理面板 ==========
    class FilmManagementPanel extends JPanel {
        private JTable table;
        private DefaultTableModel tableModel;

        FilmManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JTextField searchField = new JTextField(15);
            JButton searchBtn = new JButton("搜索");
            JButton allBtn = new JButton("查看全部");
            JButton addBtn = new JButton("新增影片");
            JButton editBtn = new JButton("修改影片");
            JButton delBtn = new JButton("删除影片");

            topPanel.add(new JLabel("影片名称："));
            topPanel.add(searchField);
            topPanel.add(searchBtn);
            topPanel.add(allBtn);
            topPanel.add(addBtn);
            topPanel.add(editBtn);
            topPanel.add(delBtn);
            add(topPanel, BorderLayout.NORTH);

            String[] cols = {"影片编号", "影片名称", "导演", "影片描述"};
            tableModel = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(tableModel);
            add(new JScrollPane(table), BorderLayout.CENTER);

            searchBtn.addActionListener(e -> loadFilms(searchField.getText().trim()));
            allBtn.addActionListener(e -> loadFilms(null));
            addBtn.addActionListener(e -> showFilmDialog(null));
            editBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一部影片");
                    return;
                }
                String id = (String) tableModel.getValueAt(row, 0);
                String name = (String) tableModel.getValueAt(row, 1);
                String producer = (String) tableModel.getValueAt(row, 2);
                String desc = (String) tableModel.getValueAt(row, 3);
                showFilmDialog(new String[]{id, name, producer, desc});
            });
            delBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一部影片");
                    return;
                }
                String id = (String) tableModel.getValueAt(row, 0);
                String name = (String) tableModel.getValueAt(row, 1);
                int r = JOptionPane.showConfirmDialog(this, "确定删除影片\"" + name + "\"？", "确认", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    int result = com.LuMinous.cinema.sys.action.UserAction.deleteFilm(id);
                    if (result == 1) {
                        JOptionPane.showMessageDialog(this, "删除成功");
                        loadFilms(null);
                    } else if (result == -1) {
                        JOptionPane.showMessageDialog(this, "未找到相关影片");
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            loadFilms(null);
        }

        void loadFilms(String name) {
            tableModel.setRowCount(0);
            List<Film> films = com.LuMinous.cinema.sys.action.UserAction.getFilmList(name);
            if (films != null) {
                for (Film f : films) {
                    tableModel.addRow(new Object[]{f.getId(), f.getName(), f.getProducer(), f.getDescription()});
                }
            }
        }

        void showFilmDialog(String[] data) {
            boolean isEdit = data != null;
            JDialog dialog = new JDialog(MainFrame.this, isEdit ? "修改影片" : "新增影片", true);
            dialog.setSize(380, 280);
            dialog.setLocationRelativeTo(MainFrame.this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JTextField nameField = new JTextField(20);
            JTextField producerField = new JTextField(20);
            JTextField descField = new JTextField(20);

            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(new JLabel("影片名称："), gbc);
            gbc.gridx = 1;
            panel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(new JLabel("导演："), gbc);
            gbc.gridx = 1;
            panel.add(producerField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(new JLabel("描述："), gbc);
            gbc.gridx = 1;
            panel.add(descField, gbc);

            if (isEdit) {
                nameField.setText(data[1]);
                producerField.setText(data[2]);
                descField.setText(data[3]);
            }

            JButton confirmBtn = new JButton(isEdit ? "修改" : "添加");
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            panel.add(confirmBtn, gbc);

            confirmBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                String producer = producerField.getText().trim();
                String desc = descField.getText().trim();
                if (name.isEmpty() || producer.isEmpty() || desc.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "所有字段不能为空");
                    return;
                }
                int result;
                if (isEdit) {
                    result = com.LuMinous.cinema.sys.action.UserAction.updateFilm(data[0], name, producer, desc);
                } else {
                    result = com.LuMinous.cinema.sys.action.UserAction.addFilm(name, producer, desc);
                }
                if (result == 1) {
                    JOptionPane.showMessageDialog(dialog, isEdit ? "修改成功" : "添加成功");
                    dialog.dispose();
                    loadFilms(null);
                } else {
                    JOptionPane.showMessageDialog(dialog, isEdit ? "修改失败" : "添加失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });

            dialog.add(panel);
            dialog.setVisible(true);
        }
    }

    // ========== 影厅管理面板 ==========
    class FilmHallManagementPanel extends JPanel {
        private JTable table;
        private DefaultTableModel tableModel;

        FilmHallManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton refreshBtn = new JButton("刷新");
            JButton addBtn = new JButton("新增影厅");
            JButton editBtn = new JButton("修改影厅");
            JButton delBtn = new JButton("删除影厅");
            topPanel.add(refreshBtn);
            topPanel.add(addBtn);
            topPanel.add(editBtn);
            topPanel.add(delBtn);
            add(topPanel, BorderLayout.NORTH);

            String[] cols = {"影厅编号", "影厅名称", "座位数"};
            tableModel = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(tableModel);
            add(new JScrollPane(table), BorderLayout.CENTER);

            refreshBtn.addActionListener(e -> loadData());
            addBtn.addActionListener(e -> showHallDialog(null));
            editBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一个影厅");
                    return;
                }
                showHallDialog(new String[]{
                        (String) tableModel.getValueAt(row, 0),
                        (String) tableModel.getValueAt(row, 1),
                        String.valueOf(tableModel.getValueAt(row, 2))
                });
            });
            delBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一个影厅");
                    return;
                }
                String id = (String) tableModel.getValueAt(row, 0);
                int r = JOptionPane.showConfirmDialog(this, "确定删除该影厅？", "确认", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    int result = com.LuMinous.cinema.sys.action.UserAction.deleteFilmHall(id);
                    if (result == 1) {
                        JOptionPane.showMessageDialog(this, "删除成功");
                        loadData();
                    } else if (result == -1) {
                        JOptionPane.showMessageDialog(this, "未找到相关影厅");
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            loadData();
        }

        void loadData() {
            tableModel.setRowCount(0);
            List<FilmHall> halls = com.LuMinous.cinema.sys.action.UserAction.getFilmHallList();
            if (halls != null) {
                for (FilmHall h : halls) {
                    tableModel.addRow(new Object[]{h.getId(), h.getName(), h.getTotalRow() * h.getTotalCol()});
                }
            }
        }

        void showHallDialog(String[] data) {
            boolean isEdit = data != null;
            JDialog dialog = new JDialog(MainFrame.this, isEdit ? "修改影厅" : "新增影厅", true);
            dialog.setSize(350, 250);
            dialog.setLocationRelativeTo(MainFrame.this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JTextField nameField = new JTextField(15);
            JSpinner rowSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));
            JSpinner colSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));

            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(new JLabel("影厅名称："), gbc);
            gbc.gridx = 1;
            panel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(new JLabel("总排数："), gbc);
            gbc.gridx = 1;
            panel.add(rowSpinner, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(new JLabel("总列数："), gbc);
            gbc.gridx = 1;
            panel.add(colSpinner, gbc);

            if (isEdit) {
                nameField.setText(data[1]);
                int total = Integer.parseInt(data[2]);
                // set reasonable defaults
            }

            JButton confirmBtn = new JButton(isEdit ? "修改" : "添加");
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            panel.add(confirmBtn, gbc);

            confirmBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                int row = (int) rowSpinner.getValue();
                int col = (int) colSpinner.getValue();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "影厅名称不能为空");
                    return;
                }
                int result;
                if (isEdit) {
                    result = com.LuMinous.cinema.sys.action.UserAction.updateFilmHall(data[0], name, row, col);
                } else {
                    result = com.LuMinous.cinema.sys.action.UserAction.addFilmHall(name, row, col);
                }
                if (result == 1) {
                    JOptionPane.showMessageDialog(dialog, isEdit ? "修改成功" : "添加成功");
                    dialog.dispose();
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(dialog, isEdit ? "修改失败" : "添加失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });

            dialog.add(panel);
            dialog.setVisible(true);
        }
    }

    // ========== 播放计划管理面板 ==========
    class FilmPlanManagementPanel extends JPanel {
        private JTable table;
        private DefaultTableModel tableModel;

        FilmPlanManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JTextField searchField = new JTextField(15);
            JButton searchBtn = new JButton("搜索");
            JButton allBtn = new JButton("查看全部");
            JButton addBtn = new JButton("新增计划");
            JButton editBtn = new JButton("修改计划");
            JButton delBtn = new JButton("删除计划");
            topPanel.add(new JLabel("影片名称："));
            topPanel.add(searchField);
            topPanel.add(searchBtn);
            topPanel.add(allBtn);
            topPanel.add(addBtn);
            topPanel.add(editBtn);
            topPanel.add(delBtn);
            add(topPanel, BorderLayout.NORTH);

            String[] cols = {"播放计划编号", "影片名称", "影片描述", "影厅名称", "开始时间", "结束时间", "余票"};
            tableModel = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(tableModel);
            add(new JScrollPane(table), BorderLayout.CENTER);

            searchBtn.addActionListener(e -> loadData(searchField.getText().trim()));
            allBtn.addActionListener(e -> loadData(null));
            addBtn.addActionListener(e -> showPlanDialog(null));
            editBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一个播放计划");
                    return;
                }
                showPlanDialog(new String[]{
                        (String) tableModel.getValueAt(row, 0),
                        (String) tableModel.getValueAt(row, 4),
                        (String) tableModel.getValueAt(row, 5)
                });
            });
            delBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一个播放计划");
                    return;
                }
                String id = (String) tableModel.getValueAt(row, 0);
                int r = JOptionPane.showConfirmDialog(this, "确定删除该播放计划？", "确认", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    int result = com.LuMinous.cinema.sys.action.UserAction.deleteFilmPlan(id);
                    if (result == 1) {
                        JOptionPane.showMessageDialog(this, "删除成功");
                        loadData(null);
                    } else if (result == -1) {
                        JOptionPane.showMessageDialog(this, "未找到相关播放计划");
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            loadData(null);
        }

        void loadData(String name) {
            tableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<FilmPlan> plans = com.LuMinous.cinema.sys.action.UserAction.getFilmPlanList(name);
            if (plans != null) {
                for (FilmPlan p : plans) {
                    String hallName = p.getFilmHall() != null ? p.getFilmHall().getName() : "";
                    int rest = p.getFilmHall() != null ? p.getFilmHall().getRestTicket() : 0;
                    String filmName = p.getFilm() != null ? p.getFilm().getName() : "";
                    String desc = p.getFilm() != null ? p.getFilm().getDescription() : "";
                    tableModel.addRow(new Object[]{
                            p.getId(), filmName, desc, hallName,
                            sdf.format(p.getBegin()), sdf.format(p.getEnd()), rest
                    });
                }
            }
        }

        void showPlanDialog(String[] data) {
            boolean isEdit = data != null;
            JDialog dialog = new JDialog(MainFrame.this, isEdit ? "修改播放计划" : "新增播放计划", true);
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(MainFrame.this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            DefaultComboBoxModel<String> filmModel = new DefaultComboBoxModel<>();
            Map<String, String> filmMap = new HashMap<>();
            JComboBox<String> filmCombo = new JComboBox<>(filmModel);

            DefaultComboBoxModel<String> hallModel = new DefaultComboBoxModel<>();
            Map<String, String> hallMap = new HashMap<>();
            JComboBox<String> hallCombo = new JComboBox<>(hallModel);

            JTextField beginField = new JTextField("2026-01-01 10:00:00", 18);
            JTextField endField = new JTextField("2026-01-01 12:00:00", 18);

            // load films
            List<Film> films = com.LuMinous.cinema.sys.action.UserAction.getFilmList(null);
            if (films != null) {
                for (Film f : films) {
                    filmModel.addElement(f.getName() + " - " + f.getProducer());
                    filmMap.put(f.getName() + " - " + f.getProducer(), f.getId());
                }
            }

            // load halls
            List<FilmHall> halls = com.LuMinous.cinema.sys.action.UserAction.getFilmHallList();
            if (halls != null) {
                for (FilmHall h : halls) {
                    hallModel.addElement(h.getName() + " (" + h.getTotalRow() * h.getTotalCol() + "座)");
                    hallMap.put(h.getName() + " (" + h.getTotalRow() * h.getTotalCol() + "座)", h.getId());
                }
            }

            if (!isEdit) {
                gbc.gridx = 0;
                gbc.gridy = 0;
                panel.add(new JLabel("选择影片："), gbc);
                gbc.gridx = 1;
                panel.add(filmCombo, gbc);

                gbc.gridx = 0;
                gbc.gridy = 1;
                panel.add(new JLabel("选择影厅："), gbc);
                gbc.gridx = 1;
                panel.add(hallCombo, gbc);
            }

            gbc.gridx = 0;
            gbc.gridy = isEdit ? 0 : 2;
            panel.add(new JLabel("开始时间："), gbc);
            gbc.gridx = 1;
            panel.add(beginField, gbc);

            gbc.gridx = 0;
            gbc.gridy = isEdit ? 1 : 3;
            panel.add(new JLabel("结束时间："), gbc);
            gbc.gridx = 1;
            panel.add(endField, gbc);

            if (isEdit) {
                beginField.setText(data[1]);
                endField.setText(data[2]);
            }

            gbc.gridx = 0;
            gbc.gridy = isEdit ? 2 : 4;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            JLabel tip = new JLabel("格式：yyyy-MM-dd HH:mm:ss");
            tip.setForeground(Color.GRAY);
            panel.add(tip, gbc);

            JButton confirmBtn = new JButton(isEdit ? "修改" : "添加");
            gbc.gridy = isEdit ? 3 : 5;
            panel.add(confirmBtn, gbc);

            confirmBtn.addActionListener(e -> {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                try {
                    Date begin = sdf.parse(beginField.getText().trim());
                    Date end = sdf.parse(endField.getText().trim());
                    if (!end.after(begin)) {
                        JOptionPane.showMessageDialog(dialog, "结束时间必须晚于开始时间");
                        return;
                    }
                    int result;
                    if (isEdit) {
                        result = com.LuMinous.cinema.sys.action.UserAction.updateFilmPlan(data[0], begin, end);
                    } else {
                        String selectedFilm = (String) filmCombo.getSelectedItem();
                        String selectedHall = (String) hallCombo.getSelectedItem();
                        if (selectedFilm == null || selectedHall == null) {
                            JOptionPane.showMessageDialog(dialog, "请选择影片和影厅");
                            return;
                        }
                        String filmId = filmMap.get(selectedFilm);
                        String hallId = hallMap.get(selectedHall);
                        result = com.LuMinous.cinema.sys.action.UserAction.addFilmPlan(filmId, hallId, begin, end);
                    }
                    if (result == 1) {
                        JOptionPane.showMessageDialog(dialog, isEdit ? "修改成功" : "添加成功");
                        dialog.dispose();
                        loadData(null);
                    } else if (result == -1) {
                        JOptionPane.showMessageDialog(dialog, "时间冲突");
                    } else if (result == -2) {
                        JOptionPane.showMessageDialog(dialog, isEdit ? "未找到相关计划" : "影片不存在");
                    } else if (result == -3) {
                        JOptionPane.showMessageDialog(dialog, "影厅不存在");
                    } else {
                        JOptionPane.showMessageDialog(dialog, "操作失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "日期格式错误，请使用 yyyy-MM-dd HH:mm:ss");
                }
            });

            dialog.add(panel);
            dialog.setVisible(true);
        }
    }

    // ========== 用户管理面板 ==========
    class UserManagementPanel extends JPanel {
        private JTable table;
        private DefaultTableModel tableModel;
        private JTable applyTable;
        private DefaultTableModel applyTableModel;

        UserManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton refreshBtn = new JButton("刷新用户");
            JButton freezeBtn = new JButton("冻结用户");
            JButton applyBtn = new JButton("解冻申请列表");
            topPanel.add(refreshBtn);
            topPanel.add(freezeBtn);
            topPanel.add(applyBtn);
            add(topPanel, BorderLayout.NORTH);

            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

            String[] userCols = {"账号", "角色", "状态"};
            tableModel = new DefaultTableModel(userCols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(tableModel);
            JScrollPane userScroll = new JScrollPane(table);
            userScroll.setBorder(BorderFactory.createTitledBorder("用户列表"));
            splitPane.setTopComponent(userScroll);

            String[] applyCols = {"申请编号", "账号", "原因", "状态"};
            applyTableModel = new DefaultTableModel(applyCols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            applyTable = new JTable(applyTableModel);
            JPanel applyPanel = new JPanel(new BorderLayout());
            applyPanel.setBorder(BorderFactory.createTitledBorder("解冻申请"));

            JPanel applyBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton approveBtn = new JButton("同意");
            JButton rejectBtn = new JButton("驳回");
            applyBtnPanel.add(approveBtn);
            applyBtnPanel.add(rejectBtn);
            applyPanel.add(applyBtnPanel, BorderLayout.NORTH);
            applyPanel.add(new JScrollPane(applyTable), BorderLayout.CENTER);
            splitPane.setBottomComponent(applyPanel);

            splitPane.setDividerLocation(250);
            splitPane.setResizeWeight(0.5);
            add(splitPane, BorderLayout.CENTER);

            refreshBtn.addActionListener(e -> loadUsers());
            freezeBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一个用户");
                    return;
                }
                String username = (String) tableModel.getValueAt(row, 0);
                int r = JOptionPane.showConfirmDialog(this, "确定冻结用户\"" + username + "\"？", "确认", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    int result = com.LuMinous.cinema.sys.action.UserAction.frozenUser(username);
                    if (result == 1) {
                        JOptionPane.showMessageDialog(this, "冻结成功");
                        loadUsers();
                    } else if (result == -1) {
                        JOptionPane.showMessageDialog(this, "未找到该用户");
                    } else if (result == -2) {
                        JOptionPane.showMessageDialog(this, "该用户已被冻结");
                    } else {
                        JOptionPane.showMessageDialog(this, "操作失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            applyBtn.addActionListener(e -> loadApplies());

            approveBtn.addActionListener(e -> handleApply(1));
            rejectBtn.addActionListener(e -> handleApply(2));

            loadUsers();
        }

        void loadUsers() {
            tableModel.setRowCount(0);
            List<User> users = com.LuMinous.cinema.sys.action.UserAction.getUserList();
            if (users != null) {
                for (User u : users) {
                    tableModel.addRow(new Object[]{
                            u.getUsername(),
                            u.isManager() ? "管理员" : "普通用户",
                            u.getState() == 1 ? "正常" : "冻结"
                    });
                }
            }
        }

        void loadApplies() {
            applyTableModel.setRowCount(0);
            List<UnfrozenApply> applies = com.LuMinous.cinema.sys.action.UserAction.getUnfrozenApplyList();
            if (applies != null) {
                for (UnfrozenApply a : applies) {
                    String state = a.getState() == 0 ? "待处理" : a.getState() == 1 ? "已通过" : "已驳回";
                    applyTableModel.addRow(new Object[]{a.getId(), a.getUsername(), a.getReason(), state});
                }
            }
        }

        void handleApply(int approve) {
            int row = applyTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条申请");
                return;
            }
            String id = (String) applyTableModel.getValueAt(row, 0);
            int result = com.LuMinous.cinema.sys.action.UserAction.unfrozenUser(id, approve);
            if (result == 1) {
                JOptionPane.showMessageDialog(this, "操作成功");
                loadApplies();
                loadUsers();
            } else if (result == -1) {
                JOptionPane.showMessageDialog(this, "该申请已处理");
            } else {
                JOptionPane.showMessageDialog(this, "操作失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ========== 管理员订单面板 ==========
    class AdminOrderPanel extends JPanel {
        private JTable table;
        private DefaultTableModel tableModel;

        AdminOrderPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton refreshBtn = new JButton("刷新");
            JButton auditBtn = new JButton("审核通过");
            topPanel.add(refreshBtn);
            topPanel.add(auditBtn);
            add(topPanel, BorderLayout.NORTH);

            String[] cols = {"订单编号", "影片名称", "开始时间", "结束时间", "座位信息", "订单用户", "订单状态"};
            tableModel = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(tableModel);
            add(new JScrollPane(table), BorderLayout.CENTER);

            refreshBtn.addActionListener(e -> loadOrders());
            auditBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一个订单");
                    return;
                }
                String orderId = (String) tableModel.getValueAt(row, 0);
                int result = com.LuMinous.cinema.sys.action.UserAction.auditOrder(orderId);
                if (result == 1) {
                    JOptionPane.showMessageDialog(this, "审核成功");
                    loadOrders();
                } else {
                    JOptionPane.showMessageDialog(this, "审核失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });

            loadOrders();
        }

        void loadOrders() {
            tableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<Order> orders = com.LuMinous.cinema.sys.action.UserAction.getOrderList();
            if (orders != null) {
                for (Order o : orders) {
                    String state = o.getState() == 0 ? "退订中" : o.getState() == 1 ? "正常" : "已退订";
                    tableModel.addRow(new Object[]{
                            o.getId(), o.getFilmName(),
                            sdf.format(o.getBegin()), sdf.format(o.getEnd()),
                            o.getSeatInfo(), o.getOwner(), state
                    });
                }
            }
        }
    }

    // ========== 用户订单面板 ==========
    class UserOrderPanel extends JPanel {
        private JTable table;
        private DefaultTableModel tableModel;

        UserOrderPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton refreshBtn = new JButton("刷新");
            JButton cancelBtn = new JButton("取消订单");
            topPanel.add(refreshBtn);
            topPanel.add(cancelBtn);
            add(topPanel, BorderLayout.NORTH);

            String[] cols = {"订单编号", "影片名称", "开始时间", "结束时间", "座位信息", "订单状态"};
            tableModel = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(tableModel);
            add(new JScrollPane(table), BorderLayout.CENTER);

            refreshBtn.addActionListener(e -> loadOrders());
            cancelBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "请先选择一个订单");
                    return;
                }
                String orderId = (String) tableModel.getValueAt(row, 0);
                int r = JOptionPane.showConfirmDialog(this, "确定取消该订单？", "确认", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    int result = com.LuMinous.cinema.sys.action.UserAction.cancelOrder(orderId);
                    if (result == 1) {
                        JOptionPane.showMessageDialog(this, "订单取消申请已发送");
                        loadOrders();
                    } else if (result == -1) {
                        JOptionPane.showMessageDialog(this, "未找到相关订单");
                    } else if (result == -2) {
                        JOptionPane.showMessageDialog(this, "订单正在取消中或已退订");
                    } else {
                        JOptionPane.showMessageDialog(this, "取消失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            loadOrders();
        }

        void loadOrders() {
            tableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<Order> orders = com.LuMinous.cinema.sys.action.UserAction.getUserOrderList(currentUser.getUsername());
            if (orders != null) {
                for (Order o : orders) {
                    String state = o.getState() == 0 ? "退订中" : o.getState() == 1 ? "正常" : "已退订";
                    tableModel.addRow(new Object[]{
                            o.getId(), o.getFilmName(),
                            sdf.format(o.getBegin()), sdf.format(o.getEnd()),
                            o.getSeatInfo(), state
                    });
                }
            }
        }
    }

    // ========== 购票面板 ==========
    class BuyTicketPanel extends JPanel {
        private JTable planTable;
        private DefaultTableModel planTableModel;
        private SeatButton[][] seatButtons;
        private JPanel seatPanel;
        private FilmPlan selectedPlan;
        private JLabel infoLabel;

        BuyTicketPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // top: plan selection
            JPanel topPanel = new JPanel(new BorderLayout());
            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JTextField searchField = new JTextField(15);
            JButton searchBtn = new JButton("搜索");
            JButton allBtn = new JButton("查看全部");
            searchPanel.add(new JLabel("影片名称："));
            searchPanel.add(searchField);
            searchPanel.add(searchBtn);
            searchPanel.add(allBtn);
            topPanel.add(searchPanel, BorderLayout.NORTH);

            String[] planCols = {"播放计划编号", "影片名称", "影片描述", "影厅名称", "开始时间", "结束时间", "余票"};
            planTableModel = new DefaultTableModel(planCols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            planTable = new JTable(planTableModel);
            JScrollPane planScroll = new JScrollPane(planTable);
            planScroll.setPreferredSize(new Dimension(0, 200));
            planScroll.setBorder(BorderFactory.createTitledBorder("播放计划列表"));
            topPanel.add(planScroll, BorderLayout.CENTER);

            // bottom: seat selection
            JPanel bottomPanel = new JPanel(new BorderLayout());
            infoLabel = new JLabel("请在上方选择播放计划，然后点击下方座位进行选座");
            infoLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            bottomPanel.add(infoLabel, BorderLayout.NORTH);

            seatPanel = new JPanel();
            seatPanel.setBorder(BorderFactory.createTitledBorder("座位图"));
            bottomPanel.add(new JScrollPane(seatPanel), BorderLayout.CENTER);

            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topPanel, bottomPanel);
            splitPane.setDividerLocation(280);
            splitPane.setResizeWeight(0.4);
            add(splitPane, BorderLayout.CENTER);

            searchBtn.addActionListener(e -> loadPlans(searchField.getText().trim()));
            allBtn.addActionListener(e -> loadPlans(null));

            planTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    int row = planTable.getSelectedRow();
                    if (row >= 0) {
                        String planId = (String) planTableModel.getValueAt(row, 0);
                        loadSeats(planId);
                    }
                }
            });

            loadPlans(null);
        }

        void loadPlans(String name) {
            planTableModel.setRowCount(0);
            selectedPlan = null;
            seatPanel.removeAll();
            seatPanel.revalidate();
            seatPanel.repaint();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<FilmPlan> plans = com.LuMinous.cinema.sys.action.UserAction.getFilmPlanList(name);
            if (plans != null) {
                for (FilmPlan p : plans) {
                    String hallName = p.getFilmHall() != null ? p.getFilmHall().getName() : "";
                    int rest = p.getFilmHall() != null ? p.getFilmHall().getRestTicket() : 0;
                    String filmName = p.getFilm() != null ? p.getFilm().getName() : "";
                    String desc = p.getFilm() != null ? p.getFilm().getDescription() : "";
                    planTableModel.addRow(new Object[]{
                            p.getId(), filmName, desc, hallName,
                            sdf.format(p.getBegin()), sdf.format(p.getEnd()), rest
                    });
                }
            }
        }

        void loadSeats(String planId) {
            List<FilmPlan> plans = com.LuMinous.cinema.sys.action.UserAction.getFilmPlanList(null);
            if (plans == null) return;
            selectedPlan = plans.stream().filter(p -> p.getId().equals(planId)).findFirst().orElse(null);
            if (selectedPlan == null || selectedPlan.getFilmHall() == null) return;

            FilmHall hall = selectedPlan.getFilmHall();
            int rows = hall.getTotalRow();
            int cols = hall.getTotalCol();

            seatPanel.removeAll();
            seatPanel.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(1, 1, 1, 1);

            // column headers
            gbc.gridx = 0;
            gbc.gridy = 0;
            seatPanel.add(new JLabel(""), gbc);
            for (int c = 0; c < cols; c++) {
                gbc.gridx = c + 1;
                JLabel label = new JLabel(String.valueOf(c), SwingConstants.CENTER);
                label.setPreferredSize(new Dimension(40, 20));
                seatPanel.add(label, gbc);
            }

            seatButtons = new SeatButton[rows][cols];
            for (int r = 0; r < rows; r++) {
                gbc.gridx = 0;
                gbc.gridy = r + 1;
                JLabel rowLabel = new JLabel(String.valueOf(r), SwingConstants.CENTER);
                rowLabel.setPreferredSize(new Dimension(20, 30));
                seatPanel.add(rowLabel, gbc);

                for (int c = 0; c < cols; c++) {
                    gbc.gridx = c + 1;
                    SeatButton btn = new SeatButton(r, c, hall.hasOwner(r, c));
                    btn.setPreferredSize(new Dimension(38, 28));
                    btn.setMargin(new Insets(0, 0, 0, 0));
                    btn.setFont(new Font("Arial", Font.PLAIN, 9));
                    btn.addActionListener(e -> onSeatClick(btn));
                    seatButtons[r][c] = btn;
                    seatPanel.add(btn, gbc);
                }
            }

            infoLabel.setText("影片：" + (selectedPlan.getFilm() != null ? selectedPlan.getFilm().getName() : "") +
                    " | 影厅：" + hall.getName() +
                    " | 余票：" + hall.getRestTicket());
            seatPanel.revalidate();
            seatPanel.repaint();
        }

        void onSeatClick(SeatButton btn) {
            if (btn.occupied) {
                JOptionPane.showMessageDialog(this, "该座位已被售出");
                return;
            }
            int r = JOptionPane.showConfirmDialog(this,
                    "确定购买 第" + btn.row + "排 第" + btn.col + "列 的座位吗？",
                    "确认购票", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                int result = com.LuMinous.cinema.sys.action.UserAction.orderSeatOnline(
                        selectedPlan.getId(), btn.row, btn.col, currentUser.getUsername());
                if (result == 1) {
                    JOptionPane.showMessageDialog(this, "购票成功！");
                    loadPlans(null);
                } else {
                    JOptionPane.showMessageDialog(this, "购票失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    static class SeatButton extends JButton {
        int row, col;
        boolean occupied;

        SeatButton(int row, int col, boolean occupied) {
            super(" ");
            this.row = row;
            this.col = col;
            this.occupied = occupied;
            if (occupied) {
                setBackground(Color.RED);
                setForeground(Color.WHITE);
            } else {
                setBackground(Color.GREEN);
                setForeground(Color.BLACK);
            }
            setOpaque(true);
            setBorderPainted(true);
        }
    }
}