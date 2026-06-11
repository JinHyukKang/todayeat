// comment.js — 게시글 상세 페이지 댓글 기능
//
// 이 파일보다 먼저 로드해야 하는 파일:
//   page-data.js — postId, isLoggedIn 전역 변수를 data-* 속성에서 읽어서 설정함

// ── 페이지 로드 시 댓글 목록 자동 조회 ─────────────────────────
loadComments();

// ── 댓글 목록 조회 ──────────────────────────────────────────────
function loadComments() {
    fetch('/comment/' + postId)
        .then(function(response) {
            return response.json();
        })
        .then(function(comments) {
            const list = document.getElementById('comment-list');
            list.innerHTML = '';

            document.getElementById('comment-count').textContent = comments.length;

            if (comments.length === 0) {
                list.innerHTML = '<p class="text-muted text-sm" style="padding:16px 0;">첫 번째 댓글을 작성해보세요!</p>';
                return;
            }

            comments.forEach(function(comment) {
                list.appendChild(renderComment(comment));
            });
        });
}

// ── 댓글 카드 생성 ──────────────────────────────────────────────
function renderComment(comment) {
    const item = document.createElement('div');
    item.className = 'comment-item';

    const header = document.createElement('div');
    header.className = 'comment-header';

    const authorArea = document.createElement('div');
    authorArea.className = 'flex gap-8';
    authorArea.style.alignItems = 'center';

    const author = document.createElement('strong');
    author.className = 'comment-author';
    author.textContent = comment.memberName;        // textContent: XSS 안전

    const date = document.createElement('span');
    date.className = 'comment-date';
    date.textContent = comment.commentCreatedAt;

    authorArea.appendChild(author);
    authorArea.appendChild(date);
    header.appendChild(authorArea);

    // 본인 댓글에만 삭제 버튼 추가 (myComment 는 서버에서 판단)
    if (comment.myComment) {
        const deleteBtn = document.createElement('button');
        deleteBtn.className = 'btn btn-danger btn-sm';
        deleteBtn.textContent = '삭제';
        deleteBtn.onclick = function() {
            deleteComment(comment.commentId);
        };
        header.appendChild(deleteBtn);
    }

    item.appendChild(header);

    const body = document.createElement('div');
    body.className = 'comment-body';
    body.textContent = comment.commentContent;      // textContent: XSS 안전
    item.appendChild(body);

    return item;
}

// ── 댓글 등록 ────────────────────────────────────────────────────
function writeComment() {
    if (!isLoggedIn) {
        alert('로그인이 필요합니다.');
        window.location.href = '/member/login-form';
        return;
    }

    const input = document.getElementById('comment-input');
    const content = input.value.trim();
    if (!content) {
        alert('댓글 내용을 입력하세요.');
        return;
    }

    fetch('/comment/write', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ postId: postId, commentContent: content })
    })
    .then(function(response) {
        if (response.status === 401) {
            window.location.href = '/member/login-form';
            return null;
        }
        return response.json();
    })
    .then(function(data) {
        if (!data) return;
        input.value = '';
        loadComments();
    });
}

// ── 댓글 삭제 ────────────────────────────────────────────────────
function deleteComment(commentId) {
    if (!confirm('댓글을 삭제하시겠습니까?')) return;

    fetch('/comment/delete/' + commentId, { method: 'POST' })
        .then(function(response) {
            if (response.status === 401) {
                window.location.href = '/member/login-form';
                return null;
            }
            return response.json();
        })
        .then(function(data) {
            if (!data) return;
            if (data.success) {
                loadComments();
            }
        });
}
