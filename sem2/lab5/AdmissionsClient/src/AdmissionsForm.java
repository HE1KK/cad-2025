import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class AdmissionsForm extends JFrame {
    private JList<String> applicantList;
    private DefaultListModel<String> listModel;
    private List<Long> applicantIds = new ArrayList<>();
    private String authHeader;

    public AdmissionsForm(String authHeader, String username) {
        this.authHeader = authHeader;

        setTitle("Приёмная комиссия — клиент (" + username + ")");
        setSize(750, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        listModel = new DefaultListModel<>();
        applicantList = new JList<>(listModel);
        applicantList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(applicantList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton refreshButton = new JButton("Обновить список");
        JButton deleteButton = new JButton("Удалить выбранное");
        JButton switchUserButton = new JButton("Сменить пользователя");

        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(switchUserButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadApplicants());
        deleteButton.addActionListener(e -> deleteSelectedApplicant());
        switchUserButton.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        SwingUtilities.invokeLater(this::loadApplicants);
    }

    private void loadApplicants() {
        try {
            URL url = URI.create("http://localhost:8080/api").toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);
            int responseCode = conn.getResponseCode();
            System.out.println("GET /api -> Response Code: " + responseCode);

            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder jsonResponse = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    jsonResponse.append(inputLine);
                }
                in.close();
                String body = jsonResponse.toString().trim();
                System.out.println("Ответ сервера: " + body);

                if (body.startsWith("<")) {
                    JOptionPane.showMessageDialog(this,
                            "Сервер вернул HTML вместо JSON. Проверьте, что запущен сервер 5-й лабы (demo5).");
                    return;
                }

                parseJson(body);
            } else if (responseCode == 401) {
                JOptionPane.showMessageDialog(this, "Неверный логин или пароль (401)!");
            } else if (responseCode == 302) {
                JOptionPane.showMessageDialog(this,
                        "Сервер перенаправил на /login (302). Проверьте, что запущен сервер 5-й лабы с httpBasic().");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка загрузки данных (код " + responseCode + ")");
            }
        } catch (ConnectException e) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось подключиться к http://localhost:8080!\nУбедитесь, что сервер DemoApplication (demo5) запущен.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Ошибка клиента: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void deleteSelectedApplicant() {
        int selectedIndex = applicantList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Сначала выберите заявление в списке.");
            return;
        }

        Long id = applicantIds.get(selectedIndex);
        try {
            URL url = URI.create("http://localhost:8080/api/" + id).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            int responseCode = conn.getResponseCode();
            System.out.println("DELETE /api/" + id + " -> Response Code: " + responseCode);

            if (responseCode == 200 || responseCode == 204) {
                loadApplicants();
            } else if (responseCode == 403) {
                JOptionPane.showMessageDialog(this,
                        "Доступ запрещён (403)! Удалять заявления может только MODERATOR.");
            } else if (responseCode == 401) {
                JOptionPane.showMessageDialog(this, "Ошибка авторизации (401)!");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка удаления (код " + responseCode + ")");
            }
        } catch (ConnectException e) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось подключиться к серверу!\nПроверьте, что DemoApplication (demo5) запущен.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Ошибка клиента: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void parseJson(String json) {
        listModel.clear();
        applicantIds.clear();

        json = json.trim();
        if (json.isEmpty() || json.equals("[]")) {
            return;
        }

        List<String> applicants = splitObjects(json);
        for (String appJson : applicants) {
            String commentsPart = "";
            String mainPart = appJson;

            int commentsIdx = appJson.indexOf("\"comments\":");
            if (commentsIdx != -1) {
                int arrStart = appJson.indexOf('[', commentsIdx);
                if (arrStart != -1) {
                    int arrEnd = findMatchingBracket(appJson, arrStart);
                    if (arrEnd != -1) {
                        commentsPart = appJson.substring(arrStart, arrEnd + 1);
                        mainPart = appJson.substring(0, commentsIdx) + appJson.substring(arrEnd + 1);
                    }
                }
            }

            String idStr = extractField(mainPart, "id");
            if (!idStr.matches("\\d+")) {
                continue;
            }

            String fullName = extractField(mainPart, "fullName");
            String specialty = extractField(mainPart, "specialty");
            String score = extractField(mainPart, "score");
            boolean accepted = Boolean.parseBoolean(extractField(mainPart, "accepted"));
            String status = accepted ? "Зачислен" : "На рассмотрении";

            StringBuilder commentsText = new StringBuilder();
            if (!commentsPart.isEmpty()) {
                List<String> commentObjs = splitObjects(commentsPart);
                for (String cObj : commentObjs) {
                    String text = extractField(cObj, "text");
                    if (!text.isEmpty()) {
                        if (commentsText.length() > 0) {
                            commentsText.append("; ");
                        }
                        commentsText.append(text);
                    }
                }
            }

            String line = "#" + idStr + " | " + fullName + " — " + specialty
                    + " | ЕГЭ: " + score + " | Статус: " + status;
            if (commentsText.length() > 0) {
                line += " | Комментарии: " + commentsText;
            }

            applicantIds.add(Long.parseLong(idStr));
            listModel.addElement(line);
        }
    }

    private int findMatchingBracket(String text, int openIndex) {
        int depth = 0;
        boolean inString = false;
        for (int i = openIndex; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"' && (i == 0 || text.charAt(i - 1) != '\\')) {
                inString = !inString;
            } else if (!inString) {
                if (c == '[') {
                    depth++;
                } else if (c == ']') {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private List<String> splitObjects(String json) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        int start = -1;
        boolean inString = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
            } else if (!inString) {
                if (c == '{') {
                    if (depth == 0) {
                        start = i;
                    }
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0 && start != -1) {
                        result.add(json.substring(start, i + 1));
                        start = -1;
                    }
                }
            }
        }
        return result;
    }

    private String extractField(String json, String fieldName) {
        String key = "\"" + fieldName + "\":";
        int start = json.indexOf(key);
        if (start == -1) {
            return "";
        }
        start += key.length();

        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }

        if (start < json.length() && json.charAt(start) == '"') {
            start++;
            int end = start;
            while (end < json.length()) {
                if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') {
                    break;
                }
                end++;
            }
            return json.substring(start, end);
        } else {
            int end = start;
            while (end < json.length()
                    && json.charAt(end) != ','
                    && json.charAt(end) != '}'
                    && json.charAt(end) != ']') {
                end++;
            }
            return json.substring(start, end).trim();
        }
    }
}